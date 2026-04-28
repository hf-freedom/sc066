package com.hostel.management.entity;

import com.hostel.management.enums.BookingStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Booking {
    private String id;
    private String houseId;
    private String guestName;
    private String guestPhone;
    private String guestIdCard;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer nights;
    private Integer guestCount;
    private BigDecimal roomRate;
    private BigDecimal totalAmount;
    private BigDecimal depositAmount;
    private BookingStatus status;
    private Boolean isRefunded;
    private BigDecimal refundAmount;
    private Boolean isDepositRefunded;
    private BigDecimal depositRefundAmount;
    private BigDecimal depositDeductedAmount;
    private LocalDateTime depositRefundedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
