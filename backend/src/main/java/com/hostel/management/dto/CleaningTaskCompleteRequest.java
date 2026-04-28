package com.hostel.management.dto;

import lombok.Data;

@Data
public class CleaningTaskCompleteRequest {
    private String cleanerName;
    private String cleanerPhone;
    private String remarks;
    private Boolean hasDamage;
    private String damageDescription;
    private java.math.BigDecimal damageAmount;
}
