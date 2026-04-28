package com.hostel.management.controller;

import com.hostel.management.dto.ApiResponse;
import com.hostel.management.entity.Settlement;
import com.hostel.management.enums.SettlementStatus;
import com.hostel.management.service.SettlementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settlements")
@CrossOrigin(origins = "*")
public class SettlementController {

    @Autowired
    private SettlementService settlementService;

    @GetMapping("/{id}")
    public ApiResponse<Settlement> getSettlementById(@PathVariable String id) {
        Settlement settlement = settlementService.getSettlementById(id);
        if (settlement == null) {
            return ApiResponse.error(404, "结算单不存在");
        }
        return ApiResponse.success(settlement);
    }

    @GetMapping
    public ApiResponse<List<Settlement>> getAllSettlements() {
        List<Settlement> settlements = settlementService.getAllSettlements();
        return ApiResponse.success(settlements);
    }

    @GetMapping("/landlord/{landlordId}")
    public ApiResponse<List<Settlement>> getSettlementsByLandlord(@PathVariable String landlordId) {
        List<Settlement> settlements = settlementService.getSettlementsByLandlord(landlordId);
        return ApiResponse.success(settlements);
    }

    @GetMapping("/status/{status}")
    public ApiResponse<List<Settlement>> getSettlementsByStatus(@PathVariable SettlementStatus status) {
        List<Settlement> settlements = settlementService.getSettlementsByStatus(status);
        return ApiResponse.success(settlements);
    }

    @GetMapping("/available")
    public ApiResponse<List<Settlement>> getAvailableSettlements() {
        List<Settlement> settlements = settlementService.getAvailableSettlements();
        return ApiResponse.success(settlements);
    }

    @GetMapping("/pending-past-dispute")
    public ApiResponse<List<Settlement>> getPendingSettlementsPastDispute() {
        List<Settlement> settlements = settlementService.getPendingSettlementsPastDispute();
        return ApiResponse.success(settlements);
    }

    @PostMapping("/{id}/settle")
    public ApiResponse<Settlement> settleAmount(@PathVariable String id) {
        try {
            Settlement settlement = settlementService.settleAmount(id);
            return ApiResponse.success("结算成功", settlement);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/make-available")
    public ApiResponse<Void> makeSettlementAvailable(@PathVariable String id) {
        settlementService.makeSettlementAvailable(id);
        return ApiResponse.success(null);
    }
}
