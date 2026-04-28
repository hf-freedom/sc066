package com.hostel.management.service;

import com.hostel.management.entity.House;
import com.hostel.management.enums.HouseStatus;
import com.hostel.management.store.MemoryStore;
import com.hostel.management.utils.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class HouseService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private BookingService bookingService;

    public House createHouse(House house) {
        house.setId(IdGenerator.generateId());
        house.setStatus(HouseStatus.AVAILABLE);
        house.setBadReviewCount(0);
        house.setCreatedAt(LocalDateTime.now());
        house.setUpdatedAt(LocalDateTime.now());

        memoryStore.getHouses().put(house.getId(), house);
        log.info("创建房源成功: id={}, name={}", house.getId(), house.getName());
        return house;
    }

    public House getHouseById(String id) {
        return memoryStore.getHouses().get(id);
    }

    public List<House> getAllHouses() {
        return new ArrayList<>(memoryStore.getHouses().values());
    }

    public List<House> getAvailableHouses(LocalDate checkInDate, LocalDate checkOutDate) {
        List<House> allHouses = new ArrayList<>(memoryStore.getHouses().values());
        return allHouses.stream()
                .filter(house -> house.getStatus() == HouseStatus.AVAILABLE)
                .filter(house -> bookingService.isHouseAvailable(house.getId(), checkInDate, checkOutDate))
                .collect(Collectors.toList());
    }

    public House updateHouse(String id, House updatedHouse) {
        House existing = memoryStore.getHouses().get(id);
        if (existing == null) {
            return null;
        }

        if (updatedHouse.getName() != null) {
            existing.setName(updatedHouse.getName());
        }
        if (updatedHouse.getType() != null) {
            existing.setType(updatedHouse.getType());
        }
        if (updatedHouse.getMaxGuests() != null) {
            existing.setMaxGuests(updatedHouse.getMaxGuests());
        }
        if (updatedHouse.getCleaningDurationMinutes() != null) {
            existing.setCleaningDurationMinutes(updatedHouse.getCleaningDurationMinutes());
        }
        if (updatedHouse.getDepositAmount() != null) {
            existing.setDepositAmount(updatedHouse.getDepositAmount());
        }
        if (updatedHouse.getDailyPrice() != null) {
            existing.setDailyPrice(updatedHouse.getDailyPrice());
        }
        if (updatedHouse.getAddress() != null) {
            existing.setAddress(updatedHouse.getAddress());
        }
        if (updatedHouse.getDescription() != null) {
            existing.setDescription(updatedHouse.getDescription());
        }

        existing.setUpdatedAt(LocalDateTime.now());
        log.info("更新房源信息成功: id={}", id);
        return existing;
    }

    public boolean deleteHouse(String id) {
        if (memoryStore.getHouses().containsKey(id)) {
            memoryStore.getHouses().remove(id);
            log.info("删除房源成功: id={}", id);
            return true;
        }
        return false;
    }

    public void updateHouseStatus(String id, HouseStatus status) {
        House house = memoryStore.getHouses().get(id);
        if (house != null) {
            house.setStatus(status);
            if (status == HouseStatus.SUSPENDED) {
                house.setSuspendedAt(LocalDateTime.now());
            }
            house.setUpdatedAt(LocalDateTime.now());
            log.info("更新房源状态: id={}, status={}", id, status);
        }
    }

    public void incrementBadReview(String houseId) {
        House house = memoryStore.getHouses().get(houseId);
        if (house != null) {
            int newCount = house.getBadReviewCount() + 1;
            house.setBadReviewCount(newCount);
            house.setUpdatedAt(LocalDateTime.now());
            log.info("房源差评计数增加: houseId={}, count={}", houseId, newCount);
        }
    }

    public void resetBadReviewCount(String houseId) {
        House house = memoryStore.getHouses().get(houseId);
        if (house != null) {
            house.setBadReviewCount(0);
            house.setUpdatedAt(LocalDateTime.now());
            log.info("重置房源差评计数: houseId={}", houseId);
        }
    }

    public boolean isHouseAvailableForBooking(String houseId) {
        House house = memoryStore.getHouses().get(houseId);
        if (house == null) {
            return false;
        }
        return house.getStatus() == HouseStatus.AVAILABLE;
    }

    public List<House> getHousesByLandlord(String landlordId) {
        return memoryStore.getHouses().values().stream()
                .filter(h -> landlordId.equals(h.getLandlordId()))
                .collect(Collectors.toList());
    }

    public List<House> getSuspendedHouses() {
        return memoryStore.getHouses().values().stream()
                .filter(h -> h.getStatus() == HouseStatus.SUSPENDED)
                .collect(Collectors.toList());
    }

    public List<House> getCleaningHouses() {
        return memoryStore.getHouses().values().stream()
                .filter(h -> h.getStatus() == HouseStatus.CLEANING)
                .collect(Collectors.toList());
    }
}
