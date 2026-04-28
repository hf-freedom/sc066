package com.hostel.management.service;

import com.hostel.management.entity.Booking;
import com.hostel.management.entity.House;
import com.hostel.management.entity.Landlord;
import com.hostel.management.entity.Settlement;
import com.hostel.management.enums.SettlementStatus;
import com.hostel.management.store.MemoryStore;
import com.hostel.management.utils.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SettlementService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private LandlordService landlordService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private HouseService houseService;

    @Value("${app.dispute-period-days:7}")
    private Integer disputePeriodDays;

    @Value("${app.platform-service-fee-rate:0.10}")
    private BigDecimal platformFeeRate;

    public Settlement createSettlement(String bookingId, String landlordId,
                                        BigDecimal totalAmount, BigDecimal splitRatio) {
        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预订不存在");
        }

        House house = houseService.getHouseById(booking.getHouseId());
        if (house == null) {
            throw new RuntimeException("房源不存在");
        }

        BigDecimal platformFee = totalAmount.multiply(platformFeeRate);
        BigDecimal landlordAmount = totalAmount.multiply(splitRatio);

        Settlement settlement = new Settlement();
        settlement.setId(IdGenerator.generateId());
        settlement.setLandlordId(landlordId);
        settlement.setBookingId(bookingId);
        settlement.setHouseId(house.getId());
        settlement.setTotalAmount(totalAmount);
        settlement.setPlatformFee(platformFee);
        settlement.setLandlordAmount(landlordAmount);
        settlement.setDisputePeriodEnd(LocalDateTime.now().plusDays(disputePeriodDays));
        settlement.setStatus(SettlementStatus.PENDING);
        settlement.setCreatedAt(LocalDateTime.now());

        memoryStore.getSettlements().put(settlement.getId(), settlement);
        log.info("创建结算单成功: id={}, bookingId={}, landlordAmount={}",
                settlement.getId(), bookingId, landlordAmount);

        return settlement;
    }

    public Settlement getSettlementById(String id) {
        return memoryStore.getSettlements().get(id);
    }

    public List<Settlement> getAllSettlements() {
        return new ArrayList<>(memoryStore.getSettlements().values());
    }

    public List<Settlement> getSettlementsByLandlord(String landlordId) {
        return memoryStore.getSettlements().values().stream()
                .filter(s -> landlordId.equals(s.getLandlordId()))
                .collect(Collectors.toList());
    }

    public List<Settlement> getSettlementsByStatus(SettlementStatus status) {
        return memoryStore.getSettlements().values().stream()
                .filter(s -> s.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Settlement> getPendingSettlementsPastDispute() {
        LocalDateTime now = LocalDateTime.now();
        return memoryStore.getSettlements().values().stream()
                .filter(s -> s.getStatus() == SettlementStatus.PENDING)
                .filter(s -> s.getDisputePeriodEnd().isBefore(now))
                .collect(Collectors.toList());
    }

    public void makeSettlementAvailable(String settlementId) {
        Settlement settlement = getSettlementById(settlementId);
        if (settlement == null) {
            return;
        }

        if (settlement.getStatus() != SettlementStatus.PENDING) {
            return;
        }

        settlement.setStatus(SettlementStatus.AVAILABLE);
        landlordService.addPendingSettlement(
                settlement.getLandlordId(),
                settlement.getLandlordAmount()
        );

        log.info("结算单进入可结算状态: id={}, landlordId={}, amount={}",
                settlementId, settlement.getLandlordId(), settlement.getLandlordAmount());
    }

    public Settlement settleAmount(String settlementId) {
        Settlement settlement = getSettlementById(settlementId);
        if (settlement == null) {
            throw new RuntimeException("结算单不存在");
        }

        if (settlement.getStatus() != SettlementStatus.AVAILABLE) {
            throw new RuntimeException("结算单不可结算");
        }

        settlement.setStatus(SettlementStatus.SETTLED);
        settlement.setSettledAt(LocalDateTime.now());

        landlordService.settleAmount(
                settlement.getLandlordId(),
                settlement.getLandlordAmount()
        );

        log.info("结算完成: settlementId={}, amount={}", settlementId, settlement.getLandlordAmount());
        return settlement;
    }

    public void handleRefund(String bookingId, BigDecimal refundAmount) {
        List<Settlement> settlements = memoryStore.getSettlements().values().stream()
                .filter(s -> bookingId.equals(s.getBookingId()))
                .collect(Collectors.toList());

        for (Settlement settlement : settlements) {
            if (settlement.getStatus() == SettlementStatus.PENDING) {
                settlement.setStatus(SettlementStatus.SETTLED);
                settlement.setSettledAt(LocalDateTime.now());
                log.info("退款处理 - 取消待结算: settlementId={}", settlement.getId());
            } else if (settlement.getStatus() == SettlementStatus.AVAILABLE) {
                landlordService.deductPendingSettlement(
                        settlement.getLandlordId(),
                        settlement.getLandlordAmount()
                );
                settlement.setStatus(SettlementStatus.SETTLED);
                settlement.setSettledAt(LocalDateTime.now());
                log.info("退款处理 - 冲减待结算: settlementId={}, amount={}",
                        settlement.getId(), settlement.getLandlordAmount());
            }
        }
    }

    public void handleDepositDeduction(String bookingId, BigDecimal deductionAmount) {
        List<Settlement> settlements = memoryStore.getSettlements().values().stream()
                .filter(s -> bookingId.equals(s.getBookingId()))
                .collect(Collectors.toList());

        for (Settlement settlement : settlements) {
            if (settlement.getStatus() == SettlementStatus.AVAILABLE) {
                landlordService.deductPendingSettlement(
                        settlement.getLandlordId(),
                        deductionAmount
                );
                log.info("押金扣款处理 - 冲减待结算: settlementId={}, amount={}",
                        settlement.getId(), deductionAmount);
            } else if (settlement.getStatus() == SettlementStatus.PENDING) {
                BigDecimal newLandlordAmount = settlement.getLandlordAmount().subtract(deductionAmount);
                if (newLandlordAmount.compareTo(BigDecimal.ZERO) < 0) {
                    newLandlordAmount = BigDecimal.ZERO;
                }
                settlement.setLandlordAmount(newLandlordAmount);
                log.info("押金扣款处理 - 调整待结算金额: settlementId={}, deduction={}, newAmount={}",
                        settlement.getId(), deductionAmount, newLandlordAmount);
            }
        }
    }

    public List<Settlement> getAvailableSettlements() {
        return memoryStore.getSettlements().values().stream()
                .filter(s -> s.getStatus() == SettlementStatus.AVAILABLE)
                .collect(Collectors.toList());
    }
}
