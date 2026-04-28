package com.hostel.management.entity;

import com.hostel.management.enums.HouseStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class House {
    private String id;
    private String landlordId;
    private String name;
    private String type;
    private Integer maxGuests;
    private Integer cleaningDurationMinutes;
    private BigDecimal depositAmount;
    private BigDecimal dailyPrice;
    private String address;
    private String description;
    private HouseStatus status;
    private Integer badReviewCount;
    private LocalDateTime suspendedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
