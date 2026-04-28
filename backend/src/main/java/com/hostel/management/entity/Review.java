package com.hostel.management.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Review {
    private String id;
    private String bookingId;
    private String houseId;
    private String guestName;
    private BigDecimal rating;
    private String content;
    private LocalDateTime createdAt;
}
