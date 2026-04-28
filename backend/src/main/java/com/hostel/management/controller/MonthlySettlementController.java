package com.hostel.management.controller;

import com.hostel.management.dto.ApiResponse;
import com.hostel.management.entity.MonthlySettlement;
import com.hostel.management.service.MonthlySettlementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monthly-settlements")
@CrossOrigin(origins = "*")
public class MonthlySettlementController {

    @Autowired
    private MonthlySettlementService monthlySettlementService;

    @PostMapping("/generate")
    public ApiResponse<MonthlySettlement> generateMonthlySettlement(
            @RequestParam String landlordId,
            @RequestParam Integer year,
            @RequestParam Integer month) {
        try {
            MonthlySettlement settlement = monthlySettlementService.generateMonthlySettlement(landlordId, year, month);
            if (settlement == null) {
                return ApiResponse.error("该月没有结算数据");
            }
            return ApiResponse.success("生成月度结算单成功", settlement);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/generate-all")
    public ApiResponse<Void> generateAllMonthlySettlements(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        monthlySettlementService.generateAllMonthlySettlements(year, month);
        return ApiResponse.success("已触发所有房东月度结算单生成", null);
    }

    @PostMapping("/generate-previous-month")
    public ApiResponse<Void> generatePreviousMonthSettlement() {
        monthlySettlementService.generatePreviousMonthSettlement();
        return ApiResponse.success("已触发生成上月月度结算单", null);
    }

    @GetMapping("/{id}")
    public ApiResponse<MonthlySettlement> getMonthlySettlementById(@PathVariable String id) {
        MonthlySettlement settlement = monthlySettlementService.getMonthlySettlementById(id);
        if (settlement == null) {
            return ApiResponse.error(404, "月度结算单不存在");
        }
        return ApiResponse.success(settlement);
    }

    @GetMapping
    public ApiResponse<List<MonthlySettlement>> getAllMonthlySettlements() {
        List<MonthlySettlement> settlements = monthlySettlementService.getAllMonthlySettlements();
        return ApiResponse.success(settlements);
    }

    @GetMapping("/landlord/{landlordId}")
    public ApiResponse<List<MonthlySettlement>> getMonthlySettlementsByLandlord(@PathVariable String landlordId) {
        List<MonthlySettlement> settlements = monthlySettlementService.getMonthlySettlementsByLandlord(landlordId);
        return ApiResponse.success(settlements);
    }

    @GetMapping("/month")
    public ApiResponse<List<MonthlySettlement>> getMonthlySettlementsByMonth(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        List<MonthlySettlement> settlements = monthlySettlementService.getMonthlySettlementsByMonth(year, month);
        return ApiResponse.success(settlements);
    }
}
