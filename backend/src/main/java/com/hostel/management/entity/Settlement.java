package com.hostel.management.entity;

import com.hostel.management.enums.SettlementStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Settlement {
    private String id;
    private String landlordId;
    private String bookingId;
    private String houseId;
    private BigDecimal totalAmount;
    private BigDecimal platformFee;
    private BigDecimal landlordAmount;
    private LocalDateTime disputePeriodEnd;
    private SettlementStatus status;
    private LocalDateTime settledAt;
    private LocalDateTime createdAt;
}
