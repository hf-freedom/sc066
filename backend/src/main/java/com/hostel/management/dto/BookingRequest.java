package com.hostel.management.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BookingRequest {
    private String houseId;
    private String guestName;
    private String guestPhone;
    private String guestIdCard;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer guestCount;
}
