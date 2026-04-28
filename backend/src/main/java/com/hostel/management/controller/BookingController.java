package com.hostel.management.controller;

import com.hostel.management.dto.ApiResponse;
import com.hostel.management.dto.BookingRequest;
import com.hostel.management.entity.Booking;
import com.hostel.management.entity.CheckInCode;
import com.hostel.management.entity.DepositDeduction;
import com.hostel.management.enums.BookingStatus;
import com.hostel.management.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public ApiResponse<Booking> createBooking(@RequestBody BookingRequest request) {
        try {
            Booking booking = bookingService.createBooking(request);
            return ApiResponse.success("预订成功", booking);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Booking> getBookingById(@PathVariable String id) {
        Booking booking = bookingService.getBookingById(id);
        if (booking == null) {
            return ApiResponse.error(404, "预订不存在");
        }
        return ApiResponse.success(booking);
    }

    @GetMapping
    public ApiResponse<List<Booking>> getAllBookings() {
        List<Booking> bookings = bookingService.getAllBookings();
        return ApiResponse.success(bookings);
    }

    @GetMapping("/house/{houseId}")
    public ApiResponse<List<Booking>> getBookingsByHouse(@PathVariable String houseId) {
        List<Booking> bookings = bookingService.getBookingsByHouse(houseId);
        return ApiResponse.success(bookings);
    }

    @GetMapping("/status/{status}")
    public ApiResponse<List<Booking>> getBookingsByStatus(@PathVariable BookingStatus status) {
        List<Booking> bookings = bookingService.getBookingsByStatus(status);
        return ApiResponse.success(bookings);
    }

    @PostMapping("/{bookingId}/generate-checkin-code")
    public ApiResponse<CheckInCode> generateCheckInCode(@PathVariable String bookingId) {
        try {
            CheckInCode checkInCode = bookingService.generateCheckInCode(bookingId);
            return ApiResponse.success("生成入住码成功", checkInCode);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{bookingId}/checkin")
    public ApiResponse<Booking> checkIn(@PathVariable String bookingId) {
        try {
            Booking booking = bookingService.checkIn(bookingId);
            return ApiResponse.success("入住成功", booking);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{bookingId}/checkout")
    public ApiResponse<Booking> checkOut(@PathVariable String bookingId) {
        try {
            Booking booking = bookingService.checkOut(bookingId);
            return ApiResponse.success("退房成功", booking);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{bookingId}/cancel")
    public ApiResponse<Booking> cancelBooking(@PathVariable String bookingId) {
        try {
            Booking booking = bookingService.cancelBooking(bookingId);
            return ApiResponse.success("取消预订成功", booking);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{bookingId}/refund")
    public ApiResponse<Booking> refundBooking(
            @PathVariable String bookingId,
            @RequestParam BigDecimal refundAmount) {
        try {
            Booking booking = bookingService.refundBooking(bookingId, refundAmount);
            return ApiResponse.success("退款成功", booking);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/checkin-codes")
    public ApiResponse<List<CheckInCode>> getAllCheckInCodes() {
        List<CheckInCode> codes = bookingService.getAllCheckInCodes();
        return ApiResponse.success(codes);
    }

    @GetMapping("/checkin-codes/booking/{bookingId}")
    public ApiResponse<CheckInCode> getCheckInCodeByBooking(@PathVariable String bookingId) {
        CheckInCode code = bookingService.getCheckInCodeByBooking(bookingId);
        if (code == null) {
            return ApiResponse.error(404, "入住码不存在");
        }
        return ApiResponse.success(code);
    }

    @PostMapping("/validate-checkin-code")
    public ApiResponse<Boolean> validateCheckInCode(
            @RequestParam String code,
            @RequestParam String houseId) {
        boolean valid = bookingService.validateCheckInCode(code, houseId);
        return ApiResponse.success(valid ? "入住码验证成功" : "入住码验证失败", valid);
    }

    @PostMapping("/{bookingId}/refund-deposit")
    public ApiResponse<Booking> refundDeposit(
            @PathVariable String bookingId,
            @RequestParam(required = false, defaultValue = "0") BigDecimal deductedAmount) {
        try {
            Booking booking = bookingService.refundDeposit(bookingId, deductedAmount);
            return ApiResponse.success("退还押金成功", booking);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{bookingId}/deposit-deductions")
    public ApiResponse<List<DepositDeduction>> getBookingDepositDeductions(
            @PathVariable String bookingId) {
        List<DepositDeduction> deductions = bookingService.getBookingDepositDeductions(bookingId);
        return ApiResponse.success("查询成功", deductions);
    }
}
