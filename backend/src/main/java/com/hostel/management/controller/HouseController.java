package com.hostel.management.controller;

import com.hostel.management.dto.ApiResponse;
import com.hostel.management.entity.House;
import com.hostel.management.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/houses")
@CrossOrigin(origins = "*")
public class HouseController {

    @Autowired
    private HouseService houseService;

    @PostMapping
    public ApiResponse<House> createHouse(@RequestBody House house) {
        House created = houseService.createHouse(house);
        return ApiResponse.success("创建房源成功", created);
    }

    @GetMapping("/{id}")
    public ApiResponse<House> getHouseById(@PathVariable String id) {
        House house = houseService.getHouseById(id);
        if (house == null) {
            return ApiResponse.error(404, "房源不存在");
        }
        return ApiResponse.success(house);
    }

    @GetMapping
    public ApiResponse<List<House>> getAllHouses() {
        List<House> houses = houseService.getAllHouses();
        return ApiResponse.success(houses);
    }

    @GetMapping("/available")
    public ApiResponse<List<House>> getAvailableHouses(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate) {
        List<House> houses = houseService.getAvailableHouses(checkInDate, checkOutDate);
        return ApiResponse.success(houses);
    }

    @GetMapping("/landlord/{landlordId}")
    public ApiResponse<List<House>> getHousesByLandlord(@PathVariable String landlordId) {
        List<House> houses = houseService.getHousesByLandlord(landlordId);
        return ApiResponse.success(houses);
    }

    @GetMapping("/suspended")
    public ApiResponse<List<House>> getSuspendedHouses() {
        List<House> houses = houseService.getSuspendedHouses();
        return ApiResponse.success(houses);
    }

    @GetMapping("/cleaning")
    public ApiResponse<List<House>> getCleaningHouses() {
        List<House> houses = houseService.getCleaningHouses();
        return ApiResponse.success(houses);
    }

    @PutMapping("/{id}")
    public ApiResponse<House> updateHouse(@PathVariable String id, @RequestBody House house) {
        House updated = houseService.updateHouse(id, house);
        if (updated == null) {
            return ApiResponse.error(404, "房源不存在");
        }
        return ApiResponse.success("更新房源信息成功", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteHouse(@PathVariable String id) {
        boolean deleted = houseService.deleteHouse(id);
        if (!deleted) {
            return ApiResponse.error(404, "房源不存在");
        }
        return ApiResponse.success(null);
    }
}
