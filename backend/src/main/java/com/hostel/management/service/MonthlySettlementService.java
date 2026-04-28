package com.hostel.management.service;

import com.hostel.management.entity.Landlord;
import com.hostel.management.entity.MonthlySettlement;
import com.hostel.management.entity.Settlement;
import com.hostel.management.enums.SettlementStatus;
import com.hostel.management.store.MemoryStore;
import com.hostel.management.utils.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MonthlySettlementService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private SettlementService settlementService;

    @Autowired
    private LandlordService landlordService;

    public MonthlySettlement generateMonthlySettlement(String landlordId, Integer year, Integer month) {
        Landlord landlord = landlordService.getLandlordById(landlordId);
        if (landlord == null) {
            throw new RuntimeException("房东不存在");
        }

        List<Settlement> landlordSettlements = settlementService.getSettlementsByLandlord(landlordId);

        List<Settlement> monthlySettlements = landlordSettlements.stream()
                .filter(s -> {
                    LocalDateTime createdAt = s.getCreatedAt();
                    return createdAt.getYear() == year &&
                            createdAt.getMonthValue() == month;
                })
                .collect(Collectors.toList());

        if (monthlySettlements.isEmpty()) {
            log.warn("房东当月没有结算数据: landlordId={}, year={}, month={}", landlordId, year, month);
            return null;
        }

        BigDecimal totalRevenue = monthlySettlements.stream()
                .map(Settlement::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPlatformFee = monthlySettlements.stream()
                .map(Settlement::getPlatformFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSettlementAmount = monthlySettlements.stream()
                .map(Settlement::getLandlordAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> settlementIds = monthlySettlements.stream()
                .map(Settlement::getId)
                .collect(Collectors.toList());

        MonthlySettlement monthlySettlement = new MonthlySettlement();
        monthlySettlement.setId(IdGenerator.generateId());
        monthlySettlement.setLandlordId(landlordId);
        monthlySettlement.setYear(year);
        monthlySettlement.setMonth(month);
        monthlySettlement.setTotalRevenue(totalRevenue);
        monthlySettlement.setTotalPlatformFee(totalPlatformFee);
        monthlySettlement.setTotalSettlementAmount(totalSettlementAmount);
        monthlySettlement.setSettlementIds(settlementIds);
        monthlySettlement.setCreatedAt(LocalDateTime.now());

        memoryStore.getMonthlySettlements().put(monthlySettlement.getId(), monthlySettlement);

        log.info("生成月度结算单成功: id={}, landlordId={}, year={}, month={}, totalRevenue={}, platformFee={}, settlementAmount={}",
                monthlySettlement.getId(), landlordId, year, month, totalRevenue, totalPlatformFee, totalSettlementAmount);

        return monthlySettlement;
    }

    public MonthlySettlement getMonthlySettlementById(String id) {
        return memoryStore.getMonthlySettlements().get(id);
    }

    public List<MonthlySettlement> getAllMonthlySettlements() {
        return new ArrayList<>(memoryStore.getMonthlySettlements().values());
    }

    public List<MonthlySettlement> getMonthlySettlementsByLandlord(String landlordId) {
        return memoryStore.getMonthlySettlements().values().stream()
                .filter(m -> landlordId.equals(m.getLandlordId()))
                .collect(Collectors.toList());
    }

    public List<MonthlySettlement> getMonthlySettlementsByMonth(Integer year, Integer month) {
        return memoryStore.getMonthlySettlements().values().stream()
                .filter(m -> m.getYear().equals(year) && m.getMonth().equals(month))
                .collect(Collectors.toList());
    }

    public void generateAllMonthlySettlements(Integer year, Integer month) {
        List<Landlord> landlords = landlordService.getAllLandlords();
        for (Landlord landlord : landlords) {
            try {
                generateMonthlySettlement(landlord.getId(), year, month);
            } catch (Exception e) {
                log.error("生成房东月度结算单失败: landlordId={}, error={}", landlord.getId(), e.getMessage());
            }
        }
    }

    public void generatePreviousMonthSettlement() {
        YearMonth previousMonth = YearMonth.now().minusMonths(1);
        log.info("开始生成上月月度结算单: year={}, month={}", previousMonth.getYear(), previousMonth.getMonthValue());
        generateAllMonthlySettlements(previousMonth.getYear(), previousMonth.getMonthValue());
    }
}
