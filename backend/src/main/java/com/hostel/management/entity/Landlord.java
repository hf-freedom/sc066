package com.hostel.management.entity;

import com.hostel.management.enums.LandlordCreditStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Landlord {
    private String id;
    private String name;
    private String phone;
    private String email;
    private String idCard;
    private BigDecimal splitRatio;
    private String settlementAccount;
    private String settlementAccountName;
    private LandlordCreditStatus creditStatus;
    private BigDecimal pendingSettlementAmount;
    private BigDecimal settledAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
