package com.hostel.management.controller;

import com.hostel.management.dto.ApiResponse;
import com.hostel.management.entity.DepositDeduction;
import com.hostel.management.enums.DepositDeductionStatus;
import com.hostel.management.service.DepositDeductionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deposit-deductions")
@CrossOrigin(origins = "*")
public class DepositDeductionController {

    @Autowired
    private DepositDeductionService depositDeductionService;

    @GetMapping("/{id}")
    public ApiResponse<DepositDeduction> getDepositDeductionById(@PathVariable String id) {
        DepositDeduction deduction = depositDeductionService.getDepositDeductionById(id);
        if (deduction == null) {
            return ApiResponse.error(404, "扣款单不存在");
        }
        return ApiResponse.success(deduction);
    }

    @GetMapping
    public ApiResponse<List<DepositDeduction>> getAllDepositDeductions() {
        List<DepositDeduction> deductions = depositDeductionService.getAllDepositDeductions();
        return ApiResponse.success(deductions);
    }

    @GetMapping("/booking/{bookingId}")
    public ApiResponse<List<DepositDeduction>> getDepositDeductionsByBooking(@PathVariable String bookingId) {
        List<DepositDeduction> deductions = depositDeductionService.getDepositDeductionsByBooking(bookingId);
        return ApiResponse.success(deductions);
    }

    @GetMapping("/status/{status}")
    public ApiResponse<List<DepositDeduction>> getDepositDeductionsByStatus(@PathVariable DepositDeductionStatus status) {
        List<DepositDeduction> deductions = depositDeductionService.getDepositDeductionsByStatus(status);
        return ApiResponse.success(deductions);
    }

    @GetMapping("/pending")
    public ApiResponse<List<DepositDeduction>> getPendingDeductions() {
        List<DepositDeduction> deductions = depositDeductionService.getPendingDeductions();
        return ApiResponse.success(deductions);
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<DepositDeduction> approveDeduction(
            @PathVariable String id,
            @RequestParam(required = false) String reviewer) {
        try {
            DepositDeduction deduction = depositDeductionService.approveDeduction(
                    id, reviewer != null ? reviewer : "system");
            return ApiResponse.success("批准扣款单成功", deduction);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<DepositDeduction> rejectDeduction(
            @PathVariable String id,
            @RequestParam(required = false) String reviewer) {
        try {
            DepositDeduction deduction = depositDeductionService.rejectDeduction(
                    id, reviewer != null ? reviewer : "system");
            return ApiResponse.success("拒绝扣款单成功", deduction);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
