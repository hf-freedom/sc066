package com.hostel.management.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReviewRequest {
    private String bookingId;
    private String guestName;
    private BigDecimal rating;
    private String content;
}
