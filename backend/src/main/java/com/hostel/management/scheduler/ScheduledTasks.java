package com.hostel.management.scheduler;

import com.hostel.management.entity.CleaningTask;
import com.hostel.management.entity.House;
import com.hostel.management.entity.Settlement;
import com.hostel.management.enums.HouseStatus;
import com.hostel.management.service.CleaningTaskService;
import com.hostel.management.service.HouseService;
import com.hostel.management.service.SettlementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class ScheduledTasks {

    @Autowired
    private CleaningTaskService cleaningTaskService;

    @Autowired
    private SettlementService settlementService;

    @Autowired
    private HouseService houseService;

    @Scheduled(fixedRate = 60000)
    public void scanUncompletedCleaningTasks() {
        List<CleaningTask> overdueTasks = cleaningTaskService.getOverdueCleaningTasks();
        if (!overdueTasks.isEmpty()) {
            log.warn("发现超期未完成的保洁任务: count={}", overdueTasks.size());
            for (CleaningTask task : overdueTasks) {
                log.warn("超期保洁任务: taskId={}, houseId={}, scheduledTime={}",
                        task.getId(), task.getHouseId(), task.getScheduledTime());
            }
        }
    }

    @Scheduled(fixedRate = 60000)
    public void scanPendingSettlements() {
        List<Settlement> pendingSettlements = settlementService.getPendingSettlementsPastDispute();
        if (!pendingSettlements.isEmpty()) {
            return;
        }

        log.info("发现已过纠纷期的待结算单: count={}", pendingSettlements.size());
        for (Settlement settlement : pendingSettlements) {
            try {
                settlementService.makeSettlementAvailable(settlement.getId());
                log.info("结算单进入可结算状态: settlementId={}, landlordId={}, amount={}",
                        settlement.getId(), settlement.getLandlordId(), settlement.getLandlordAmount());
            } catch (Exception e) {
                log.error("处理结算单失败: settlementId={}, error={}", settlement.getId(), e.getMessage());
            }
        }
    }

    @Scheduled(fixedRate = 300000)
    public void scanSuspendedHouses() {
        List<House> suspendedHouses = houseService.getSuspendedHouses();
        if (!suspendedHouses.isEmpty()) {
            log.warn("发现暂停售卖的房源: count={}", suspendedHouses.size());
            for (House house : suspendedHouses) {
                log.warn("暂停房源: houseId={}, name={}, badReviewCount={}, suspendedAt={}",
                        house.getId(), house.getName(), house.getBadReviewCount(), house.getSuspendedAt());
            }
        }
    }

    @Scheduled(fixedRate = 300000)
    public void scanCleaningHouses() {
        List<House> cleaningHouses = houseService.getCleaningHouses();
        if (!cleaningHouses.isEmpty()) {
            log.info("发现保洁中的房源: count={}", cleaningHouses.size());
            for (House house : cleaningHouses) {
                log.info("保洁中房源: houseId={}, name={}", house.getId(), house.getName());
            }
        }
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void dailyReport() {
        log.info("=== 每日系统报告 ===");
        long cleaningTasks = cleaningTaskService.getPendingCleaningTasks().size();
        long availableSettlements = settlementService.getAvailableSettlements().size();
        long suspendedHouses = houseService.getSuspendedHouses().size();
        long cleaningHouses = houseService.getCleaningHouses().size();

        log.info("待处理保洁任务: {}", cleaningTasks);
        log.info("可结算订单: {}", availableSettlements);
        log.info("暂停售卖房源: {}", suspendedHouses);
        log.info("保洁中房源: {}", cleaningHouses);
        log.info("==================");
    }
}
