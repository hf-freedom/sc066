package com.hostel.management.service;

import com.hostel.management.dto.CleaningTaskCompleteRequest;
import com.hostel.management.entity.Booking;
import com.hostel.management.entity.CleaningTask;
import com.hostel.management.entity.House;
import com.hostel.management.enums.CleaningTaskStatus;
import com.hostel.management.enums.HouseStatus;
import com.hostel.management.store.MemoryStore;
import com.hostel.management.utils.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CleaningTaskService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private HouseService houseService;

    @Autowired
    private DepositDeductionService depositDeductionService;

    public CleaningTask createCleaningTask(String bookingId) {
        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预订不存在");
        }

        CleaningTask task = new CleaningTask();
        task.setId(IdGenerator.generateId());
        task.setBookingId(bookingId);
        task.setHouseId(booking.getHouseId());
        task.setScheduledTime(LocalDateTime.now());
        task.setStatus(CleaningTaskStatus.PENDING);
        task.setHasDamage(false);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        memoryStore.getCleaningTasks().put(task.getId(), task);
        log.info("创建保洁任务成功: id={}, bookingId={}, houseId={}",
                task.getId(), bookingId, booking.getHouseId());

        return task;
    }

    public CleaningTask getCleaningTaskById(String id) {
        return memoryStore.getCleaningTasks().get(id);
    }

    public List<CleaningTask> getAllCleaningTasks() {
        return new ArrayList<>(memoryStore.getCleaningTasks().values());
    }

    public List<CleaningTask> getCleaningTasksByHouse(String houseId) {
        return memoryStore.getCleaningTasks().values().stream()
                .filter(t -> houseId.equals(t.getHouseId()))
                .collect(Collectors.toList());
    }

    public List<CleaningTask> getCleaningTasksByStatus(CleaningTaskStatus status) {
        return memoryStore.getCleaningTasks().values().stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<CleaningTask> getPendingCleaningTasks() {
        return memoryStore.getCleaningTasks().values().stream()
                .filter(t -> t.getStatus() == CleaningTaskStatus.PENDING)
                .collect(Collectors.toList());
    }

    public CleaningTask startCleaning(String taskId) {
        CleaningTask task = getCleaningTaskById(taskId);
        if (task == null) {
            throw new RuntimeException("保洁任务不存在");
        }

        if (task.getStatus() != CleaningTaskStatus.PENDING) {
            throw new RuntimeException("保洁任务状态不正确，无法开始");
        }

        task.setStatus(CleaningTaskStatus.IN_PROGRESS);
        task.setStartedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        log.info("开始保洁: taskId={}", taskId);
        return task;
    }

    public CleaningTask completeCleaning(String taskId, CleaningTaskCompleteRequest request) {
        CleaningTask task = getCleaningTaskById(taskId);
        if (task == null) {
            throw new RuntimeException("保洁任务不存在");
        }

        if (task.getStatus() != CleaningTaskStatus.IN_PROGRESS &&
                task.getStatus() != CleaningTaskStatus.PENDING) {
            throw new RuntimeException("保洁任务状态不正确，无法完成");
        }

        task.setStatus(CleaningTaskStatus.COMPLETED);
        task.setCompletedAt(LocalDateTime.now());
        task.setCleanerName(request.getCleanerName());
        task.setCleanerPhone(request.getCleanerPhone());
        task.setRemarks(request.getRemarks());
        task.setHasDamage(request.getHasDamage() != null && request.getHasDamage());
        task.setDamageDescription(request.getDamageDescription());
        task.setUpdatedAt(LocalDateTime.now());

        if (task.getHasDamage() && request.getDamageAmount() != null) {
            try {
                depositDeductionService.createDepositDeduction(
                        task.getBookingId(),
                        task.getHouseId(),
                        task.getId(),
                        request.getDamageDescription(),
                        request.getDamageAmount()
                );
            } catch (Exception e) {
                log.error("创建押金扣款单失败: taskId={}, error={}", taskId, e.getMessage());
            }
        }

        houseService.updateHouseStatus(task.getHouseId(), HouseStatus.AVAILABLE);

        log.info("完成保洁: taskId={}, hasDamage={}", taskId, task.getHasDamage());
        return task;
    }

    public CleaningTask cancelCleaningTask(String taskId) {
        CleaningTask task = getCleaningTaskById(taskId);
        if (task == null) {
            throw new RuntimeException("保洁任务不存在");
        }

        if (task.getStatus() == CleaningTaskStatus.COMPLETED) {
            throw new RuntimeException("已完成的保洁任务无法取消");
        }

        task.setStatus(CleaningTaskStatus.CANCELLED);
        task.setUpdatedAt(LocalDateTime.now());

        log.info("取消保洁任务: taskId={}", taskId);
        return task;
    }

    public List<CleaningTask> getOverdueCleaningTasks() {
        return memoryStore.getCleaningTasks().values().stream()
                .filter(t -> t.getStatus() == CleaningTaskStatus.PENDING)
                .filter(t -> t.getScheduledTime().plusHours(24).isBefore(LocalDateTime.now()))
                .collect(Collectors.toList());
    }
}
