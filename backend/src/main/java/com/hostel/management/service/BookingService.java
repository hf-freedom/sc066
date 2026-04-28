package com.hostel.management.service;

import com.hostel.management.dto.BookingRequest;
import com.hostel.management.entity.*;
import com.hostel.management.enums.*;
import com.hostel.management.store.MemoryStore;
import com.hostel.management.utils.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BookingService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private HouseService houseService;

    @Autowired
    private SettlementService settlementService;

    @Autowired
    private CleaningTaskService cleaningTaskService;

    @Autowired
    private DepositDeductionService depositDeductionService;

    @Value("${app.bad-review-threshold:2.0}")
    private BigDecimal badReviewThreshold;

    public Booking createBooking(BookingRequest request) {
        House house = houseService.getHouseById(request.getHouseId());
        if (house == null) {
            throw new RuntimeException("房源不存在");
        }

        if (!houseService.isHouseAvailableForBooking(request.getHouseId())) {
            throw new RuntimeException("房源当前不可预订");
        }

        if (!isHouseAvailable(request.getHouseId(), request.getCheckInDate(), request.getCheckOutDate())) {
            throw new RuntimeException("所选日期房源已被预订");
        }

        if (request.getGuestCount() > house.getMaxGuests()) {
            throw new RuntimeException("入住人数超过房源最大容量");
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        if (nights <= 0) {
            throw new RuntimeException("退房日期必须晚于入住日期");
        }

        BigDecimal totalAmount = house.getDailyPrice().multiply(BigDecimal.valueOf(nights));

        Booking booking = new Booking();
        booking.setId(IdGenerator.generateId());
        booking.setHouseId(request.getHouseId());
        booking.setGuestName(request.getGuestName());
        booking.setGuestPhone(request.getGuestPhone());
        booking.setGuestIdCard(request.getGuestIdCard());
        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());
        booking.setNights((int) nights);
        booking.setGuestCount(request.getGuestCount());
        booking.setRoomRate(house.getDailyPrice());
        booking.setTotalAmount(totalAmount);
        booking.setDepositAmount(house.getDepositAmount());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setIsRefunded(false);
        booking.setIsDepositRefunded(false);
        booking.setDepositRefundAmount(BigDecimal.ZERO);
        booking.setDepositDeductedAmount(BigDecimal.ZERO);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());

        memoryStore.getBookings().put(booking.getId(), booking);
        log.info("创建预订成功: id={}, houseId={}, checkIn={}, checkOut={}",
                booking.getId(), booking.getHouseId(), booking.getCheckInDate(), booking.getCheckOutDate());

        return booking;
    }

    public Booking getBookingById(String id) {
        return memoryStore.getBookings().get(id);
    }

    public List<Booking> getAllBookings() {
        return new ArrayList<>(memoryStore.getBookings().values());
    }

    public List<Booking> getBookingsByHouse(String houseId) {
        return memoryStore.getBookings().values().stream()
                .filter(b -> houseId.equals(b.getHouseId()))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByStatus(BookingStatus status) {
        return memoryStore.getBookings().values().stream()
                .filter(b -> b.getStatus() == status)
                .collect(Collectors.toList());
    }

    public CheckInCode generateCheckInCode(String bookingId) {
        Booking booking = getBookingById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预订不存在");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("预订状态不正确，无法生成入住码");
        }

        LocalDateTime validFrom = booking.getCheckInDate().atStartOfDay();
        LocalDateTime validTo = booking.getCheckOutDate().atTime(12, 0);

        CheckInCode checkInCode = new CheckInCode();
        checkInCode.setId(IdGenerator.generateId());
        checkInCode.setBookingId(bookingId);
        checkInCode.setHouseId(booking.getHouseId());
        checkInCode.setCode(IdGenerator.generateCheckInCode());
        checkInCode.setValidFrom(validFrom);
        checkInCode.setValidTo(validTo);
        checkInCode.setIsUsed(false);
        checkInCode.setCreatedAt(LocalDateTime.now());

        memoryStore.getCheckInCodes().put(checkInCode.getId(), checkInCode);
        log.info("生成入住码成功: bookingId={}, code={}, validFrom={}, validTo={}",
                bookingId, checkInCode.getCode(), validFrom, validTo);

        return checkInCode;
    }

    public boolean validateCheckInCode(String code, String houseId) {
        LocalDateTime now = LocalDateTime.now();
        return memoryStore.getCheckInCodes().values().stream()
                .filter(c -> code.equals(c.getCode()))
                .filter(c -> houseId.equals(c.getHouseId()))
                .filter(c -> !c.getIsUsed())
                .filter(c -> !now.isBefore(c.getValidFrom()))
                .filter(c -> !now.isAfter(c.getValidTo()))
                .findFirst()
                .map(c -> {
                    c.setIsUsed(true);
                    c.setUsedAt(now);
                    return true;
                })
                .orElse(false);
    }

    public Booking checkIn(String bookingId) {
        Booking booking = getBookingById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预订不存在");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("预订状态不正确，无法入住");
        }

        booking.setStatus(BookingStatus.CHECKED_IN);
        booking.setUpdatedAt(LocalDateTime.now());

        houseService.updateHouseStatus(booking.getHouseId(), HouseStatus.OCCUPIED);

        log.info("入住成功: bookingId={}, houseId={}", bookingId, booking.getHouseId());
        return booking;
    }

    public Booking checkOut(String bookingId) {
        Booking booking = getBookingById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预订不存在");
        }

        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new RuntimeException("预订状态不正确，无法退房");
        }

        booking.setStatus(BookingStatus.CHECKED_OUT);
        booking.setUpdatedAt(LocalDateTime.now());

        houseService.updateHouseStatus(booking.getHouseId(), HouseStatus.CLEANING);

        cleaningTaskService.createCleaningTask(bookingId);

        House house = houseService.getHouseById(booking.getHouseId());
        if (house != null) {
            Landlord landlord = memoryStore.getLandlords().get(house.getLandlordId());
            if (landlord != null) {
                settlementService.createSettlement(bookingId, house.getLandlordId(),
                        booking.getTotalAmount(), landlord.getSplitRatio());
            }
        }

        log.info("退房成功: bookingId={}, houseId={}", bookingId, booking.getHouseId());
        return booking;
    }

    public Booking cancelBooking(String bookingId) {
        Booking booking = getBookingById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预订不存在");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("预订状态不正确，无法取消");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setUpdatedAt(LocalDateTime.now());

        log.info("取消预订成功: bookingId={}", bookingId);
        return booking;
    }

    public Booking refundBooking(String bookingId, BigDecimal refundAmount) {
        Booking booking = getBookingById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预订不存在");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("入住后不允许退款订单，押金问题请通过扣款单处理");
        }

        booking.setIsRefunded(true);
        booking.setRefundAmount(refundAmount);
        booking.setStatus(BookingStatus.REFUNDED);
        booking.setUpdatedAt(LocalDateTime.now());

        settlementService.handleRefund(bookingId, refundAmount);

        log.info("退款成功: bookingId={}, refundAmount={}", bookingId, refundAmount);
        return booking;
    }

    public Booking refundDeposit(String bookingId, BigDecimal deductedAmount) {
        Booking booking = getBookingById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预订不存在");
        }

        if (booking.getStatus() != BookingStatus.CHECKED_OUT) {
            throw new RuntimeException("只有已退房的订单才能退还押金");
        }

        if (Boolean.TRUE.equals(booking.getIsDepositRefunded())) {
            throw new RuntimeException("押金已经退还过了");
        }

        List<DepositDeduction> deductions = depositDeductionService.getDepositDeductionsByBooking(bookingId);

        List<DepositDeduction> pendingDeductions = deductions.stream()
                .filter(d -> d.getStatus() == DepositDeductionStatus.PENDING)
                .collect(Collectors.toList());

        if (!pendingDeductions.isEmpty()) {
            throw new RuntimeException("存在待审批的扣款单，请先审批扣款单后再退还押金");
        }

        List<DepositDeduction> approvedDeductions = deductions.stream()
                .filter(d -> d.getStatus() == DepositDeductionStatus.APPROVED)
                .collect(Collectors.toList());

        BigDecimal approvedDeductedAmount = approvedDeductions.stream()
                .map(DepositDeduction::getDeductionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (approvedDeductedAmount.compareTo(BigDecimal.ZERO) > 0) {
            deductedAmount = approvedDeductedAmount;
        } else if (deductedAmount == null) {
            deductedAmount = BigDecimal.ZERO;
        }

        if (deductedAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("扣款金额不能为负数");
        }

        if (deductedAmount.compareTo(booking.getDepositAmount()) > 0) {
            throw new RuntimeException("扣款金额不能超过押金金额");
        }

        BigDecimal refundAmount = booking.getDepositAmount().subtract(deductedAmount);

        booking.setIsDepositRefunded(true);
        booking.setDepositRefundAmount(refundAmount);
        booking.setDepositDeductedAmount(deductedAmount);
        booking.setDepositRefundedAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());

        log.info("退还押金成功: bookingId={}, depositAmount={}, deductedAmount={}, refundAmount={}",
                bookingId, booking.getDepositAmount(), deductedAmount, refundAmount);
        return booking;
    }

    public List<DepositDeduction> getBookingDepositDeductions(String bookingId) {
        return depositDeductionService.getDepositDeductionsByBooking(bookingId);
    }

    public boolean isHouseAvailable(String houseId, LocalDate checkInDate, LocalDate checkOutDate) {
        List<Booking> houseBookings = memoryStore.getBookings().values().stream()
                .filter(b -> houseId.equals(b.getHouseId()))
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED &&
                        b.getStatus() != BookingStatus.REFUNDED)
                .collect(Collectors.toList());

        for (Booking booking : houseBookings) {
            LocalDate bookingCheckIn = booking.getCheckInDate();
            LocalDate bookingCheckOut = booking.getCheckOutDate();

            if (!(checkOutDate.isBefore(bookingCheckIn) || checkInDate.isAfter(bookingCheckOut)
                    || checkOutDate.isEqual(bookingCheckIn) || checkInDate.isEqual(bookingCheckOut))) {
                return false;
            }
        }
        return true;
    }

    public CheckInCode getCheckInCodeByBooking(String bookingId) {
        return memoryStore.getCheckInCodes().values().stream()
                .filter(c -> bookingId.equals(c.getBookingId()))
                .findFirst()
                .orElse(null);
    }

    public List<CheckInCode> getAllCheckInCodes() {
        return new ArrayList<>(memoryStore.getCheckInCodes().values());
    }
}
