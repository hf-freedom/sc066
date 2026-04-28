package com.hostel.management.store;

import com.hostel.management.entity.*;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MemoryStore {

    private final Map<String, Landlord> landlords = new ConcurrentHashMap<>();
    private final Map<String, House> houses = new ConcurrentHashMap<>();
    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();
    private final Map<String, CheckInCode> checkInCodes = new ConcurrentHashMap<>();
    private final Map<String, CleaningTask> cleaningTasks = new ConcurrentHashMap<>();
    private final Map<String, DepositDeduction> depositDeductions = new ConcurrentHashMap<>();
    private final Map<String, Review> reviews = new ConcurrentHashMap<>();
    private final Map<String, Settlement> settlements = new ConcurrentHashMap<>();
    private final Map<String, MonthlySettlement> monthlySettlements = new ConcurrentHashMap<>();

    public Map<String, Landlord> getLandlords() {
        return landlords;
    }

    public Map<String, House> getHouses() {
        return houses;
    }

    public Map<String, Booking> getBookings() {
        return bookings;
    }

    public Map<String, CheckInCode> getCheckInCodes() {
        return checkInCodes;
    }

    public Map<String, CleaningTask> getCleaningTasks() {
        return cleaningTasks;
    }

    public Map<String, DepositDeduction> getDepositDeductions() {
        return depositDeductions;
    }

    public Map<String, Review> getReviews() {
        return reviews;
    }

    public Map<String, Settlement> getSettlements() {
        return settlements;
    }

    public Map<String, MonthlySettlement> getMonthlySettlements() {
        return monthlySettlements;
    }
}
