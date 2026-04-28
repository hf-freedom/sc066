package com.hostel.management.service;

import com.hostel.management.entity.DepositDeduction;
import com.hostel.management.enums.DepositDeductionStatus;
import com.hostel.management.store.MemoryStore;
import com.hostel.management.utils.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DepositDeductionService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private SettlementService settlementService;

    public DepositDeduction createDepositDeduction(String bookingId, String houseId,
                                                     String cleaningTaskId, String damageDescription,
                                                     BigDecimal deductionAmount) {
        DepositDeduction deduction = new DepositDeduction();
        deduction.setId(IdGenerator.generateId());
        deduction.setBookingId(bookingId);
        deduction.setHouseId(houseId);
        deduction.setCleaningTaskId(cleaningTaskId);
        deduction.setDamageDescription(damageDescription);
        deduction.setDeductionAmount(deductionAmount);
        deduction.setStatus(DepositDeductionStatus.PENDING);
        deduction.setCreatedAt(LocalDateTime.now());
        deduction.setUpdatedAt(LocalDateTime.now());

        memoryStore.getDepositDeductions().put(deduction.getId(), deduction);
        log.info("创建押金扣款单成功: id={}, bookingId={}, amount={}",
                deduction.getId(), bookingId, deductionAmount);

        return deduction;
    }

    public DepositDeduction getDepositDeductionById(String id) {
        return memoryStore.getDepositDeductions().get(id);
    }

    public List<DepositDeduction> getAllDepositDeductions() {
        return new ArrayList<>(memoryStore.getDepositDeductions().values());
    }

    public List<DepositDeduction> getDepositDeductionsByBooking(String bookingId) {
        return memoryStore.getDepositDeductions().values().stream()
                .filter(d -> bookingId.equals(d.getBookingId()))
                .collect(Collectors.toList());
    }

    public List<DepositDeduction> getDepositDeductionsByStatus(DepositDeductionStatus status) {
        return memoryStore.getDepositDeductions().values().stream()
                .filter(d -> d.getStatus() == status)
                .collect(Collectors.toList());
    }

    public DepositDeduction approveDeduction(String id, String reviewer) {
        DepositDeduction deduction = getDepositDeductionById(id);
        if (deduction == null) {
            throw new RuntimeException("扣款单不存在");
        }

        if (deduction.getStatus() != DepositDeductionStatus.PENDING) {
            throw new RuntimeException("扣款单状态不正确，无法审批");
        }

        deduction.setStatus(DepositDeductionStatus.APPROVED);
        deduction.setReviewedBy(reviewer);
        deduction.setReviewedAt(LocalDateTime.now());
        deduction.setUpdatedAt(LocalDateTime.now());

        settlementService.handleDepositDeduction(deduction.getBookingId(), deduction.getDeductionAmount());

        log.info("批准扣款单: id={}, amount={}, reviewer={}",
                id, deduction.getDeductionAmount(), reviewer);
        return deduction;
    }

    public DepositDeduction rejectDeduction(String id, String reviewer) {
        DepositDeduction deduction = getDepositDeductionById(id);
        if (deduction == null) {
            throw new RuntimeException("扣款单不存在");
        }

        if (deduction.getStatus() != DepositDeductionStatus.PENDING) {
            throw new RuntimeException("扣款单状态不正确，无法审批");
        }

        deduction.setStatus(DepositDeductionStatus.REJECTED);
        deduction.setReviewedBy(reviewer);
        deduction.setReviewedAt(LocalDateTime.now());
        deduction.setUpdatedAt(LocalDateTime.now());

        log.info("拒绝扣款单: id={}, reviewer={}", id, reviewer);
        return deduction;
    }

    public List<DepositDeduction> getPendingDeductions() {
        return memoryStore.getDepositDeductions().values().stream()
                .filter(d -> d.getStatus() == DepositDeductionStatus.PENDING)
                .collect(Collectors.toList());
    }
}
