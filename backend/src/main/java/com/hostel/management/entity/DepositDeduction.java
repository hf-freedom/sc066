package com.hostel.management.entity;

import com.hostel.management.enums.DepositDeductionStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DepositDeduction {
    private String id;
    private String bookingId;
    private String houseId;
    private String cleaningTaskId;
    private String damageDescription;
    private BigDecimal deductionAmount;
    private DepositDeductionStatus status;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
