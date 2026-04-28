package com.hostel.management.controller;

import com.hostel.management.dto.ApiResponse;
import com.hostel.management.dto.CleaningTaskCompleteRequest;
import com.hostel.management.entity.CleaningTask;
import com.hostel.management.enums.CleaningTaskStatus;
import com.hostel.management.service.CleaningTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cleaning-tasks")
@CrossOrigin(origins = "*")
public class CleaningTaskController {

    @Autowired
    private CleaningTaskService cleaningTaskService;

    @GetMapping("/{id}")
    public ApiResponse<CleaningTask> getCleaningTaskById(@PathVariable String id) {
        CleaningTask task = cleaningTaskService.getCleaningTaskById(id);
        if (task == null) {
            return ApiResponse.error(404, "保洁任务不存在");
        }
        return ApiResponse.success(task);
    }

    @GetMapping
    public ApiResponse<List<CleaningTask>> getAllCleaningTasks() {
        List<CleaningTask> tasks = cleaningTaskService.getAllCleaningTasks();
        return ApiResponse.success(tasks);
    }

    @GetMapping("/house/{houseId}")
    public ApiResponse<List<CleaningTask>> getCleaningTasksByHouse(@PathVariable String houseId) {
        List<CleaningTask> tasks = cleaningTaskService.getCleaningTasksByHouse(houseId);
        return ApiResponse.success(tasks);
    }

    @GetMapping("/status/{status}")
    public ApiResponse<List<CleaningTask>> getCleaningTasksByStatus(@PathVariable CleaningTaskStatus status) {
        List<CleaningTask> tasks = cleaningTaskService.getCleaningTasksByStatus(status);
        return ApiResponse.success(tasks);
    }

    @GetMapping("/pending")
    public ApiResponse<List<CleaningTask>> getPendingCleaningTasks() {
        List<CleaningTask> tasks = cleaningTaskService.getPendingCleaningTasks();
        return ApiResponse.success(tasks);
    }

    @GetMapping("/overdue")
    public ApiResponse<List<CleaningTask>> getOverdueCleaningTasks() {
        List<CleaningTask> tasks = cleaningTaskService.getOverdueCleaningTasks();
        return ApiResponse.success(tasks);
    }

    @PostMapping("/{taskId}/start")
    public ApiResponse<CleaningTask> startCleaning(@PathVariable String taskId) {
        try {
            CleaningTask task = cleaningTaskService.startCleaning(taskId);
            return ApiResponse.success("开始保洁成功", task);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{taskId}/complete")
    public ApiResponse<CleaningTask> completeCleaning(
            @PathVariable String taskId,
            @RequestBody CleaningTaskCompleteRequest request) {
        try {
            CleaningTask task = cleaningTaskService.completeCleaning(taskId, request);
            return ApiResponse.success("完成保洁成功", task);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{taskId}/cancel")
    public ApiResponse<CleaningTask> cancelCleaningTask(@PathVariable String taskId) {
        try {
            CleaningTask task = cleaningTaskService.cancelCleaningTask(taskId);
            return ApiResponse.success("取消保洁任务成功", task);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
