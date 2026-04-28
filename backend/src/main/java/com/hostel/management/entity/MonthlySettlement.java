package com.hostel.management.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MonthlySettlement {
    private String id;
    private String landlordId;
    private Integer year;
    private Integer month;
    private BigDecimal totalRevenue;
    private BigDecimal totalPlatformFee;
    private BigDecimal totalSettlementAmount;
    private List<String> settlementIds;
    private LocalDateTime createdAt;
}
