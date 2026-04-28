package com.hostel.management.entity;

import com.hostel.management.enums.CleaningTaskStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CleaningTask {
    private String id;
    private String bookingId;
    private String houseId;
    private LocalDateTime scheduledTime;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private CleaningTaskStatus status;
    private String cleanerName;
    private String cleanerPhone;
    private String remarks;
    private Boolean hasDamage;
    private String damageDescription;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
