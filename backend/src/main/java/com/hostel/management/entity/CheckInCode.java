package com.hostel.management.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CheckInCode {
    private String id;
    private String bookingId;
    private String houseId;
    private String code;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private Boolean isUsed;
    private LocalDateTime usedAt;
    private LocalDateTime createdAt;
}
