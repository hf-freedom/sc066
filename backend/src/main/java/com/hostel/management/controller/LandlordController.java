package com.hostel.management.controller;

import com.hostel.management.dto.ApiResponse;
import com.hostel.management.entity.Landlord;
import com.hostel.management.service.LandlordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/landlords")
@CrossOrigin(origins = "*")
public class LandlordController {

    @Autowired
    private LandlordService landlordService;

    @PostMapping
    public ApiResponse<Landlord> createLandlord(@RequestBody Landlord landlord) {
        Landlord created = landlordService.createLandlord(landlord);
        return ApiResponse.success("创建房东成功", created);
    }

    @GetMapping("/{id}")
    public ApiResponse<Landlord> getLandlordById(@PathVariable String id) {
        Landlord landlord = landlordService.getLandlordById(id);
        if (landlord == null) {
            return ApiResponse.error(404, "房东不存在");
        }
        return ApiResponse.success(landlord);
    }

    @GetMapping
    public ApiResponse<List<Landlord>> getAllLandlords() {
        List<Landlord> landlords = landlordService.getAllLandlords();
        return ApiResponse.success(landlords);
    }

    @PutMapping("/{id}")
    public ApiResponse<Landlord> updateLandlord(@PathVariable String id, @RequestBody Landlord landlord) {
        Landlord updated = landlordService.updateLandlord(id, landlord);
        if (updated == null) {
            return ApiResponse.error(404, "房东不存在");
        }
        return ApiResponse.success("更新房东信息成功", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteLandlord(@PathVariable String id) {
        boolean deleted = landlordService.deleteLandlord(id);
        if (!deleted) {
            return ApiResponse.error(404, "房东不存在");
        }
        return ApiResponse.success(null);
    }
}
