package com.hostel.management.config;

import com.hostel.management.entity.*;
import com.hostel.management.enums.HouseStatus;
import com.hostel.management.enums.LandlordCreditStatus;
import com.hostel.management.store.MemoryStore;
import com.hostel.management.utils.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private MemoryStore memoryStore;

    @Override
    public void run(String... args) {
        log.info("正在初始化基础数据...");
        initializeLandlords();
        initializeHouses();
        log.info("基础数据初始化完成");
    }

    private void initializeLandlords() {
        Landlord landlord1 = new Landlord();
        landlord1.setId(IdGenerator.generateId());
        landlord1.setName("张三");
        landlord1.setPhone("13800138001");
        landlord1.setEmail("zhangsan@example.com");
        landlord1.setIdCard("110101199001011234");
        landlord1.setSplitRatio(new BigDecimal("0.80"));
        landlord1.setSettlementAccount("6222021234567890123");
        landlord1.setSettlementAccountName("张三");
        landlord1.setCreditStatus(LandlordCreditStatus.GOOD);
        landlord1.setPendingSettlementAmount(BigDecimal.ZERO);
        landlord1.setSettledAmount(BigDecimal.ZERO);
        landlord1.setCreatedAt(LocalDateTime.now());
        landlord1.setUpdatedAt(LocalDateTime.now());

        Landlord landlord2 = new Landlord();
        landlord2.setId(IdGenerator.generateId());
        landlord2.setName("李四");
        landlord2.setPhone("13800138002");
        landlord2.setEmail("lisi@example.com");
        landlord2.setIdCard("110101199002021234");
        landlord2.setSplitRatio(new BigDecimal("0.75"));
        landlord2.setSettlementAccount("6222021234567890456");
        landlord2.setSettlementAccountName("李四");
        landlord2.setCreditStatus(LandlordCreditStatus.EXCELLENT);
        landlord2.setPendingSettlementAmount(BigDecimal.ZERO);
        landlord2.setSettledAmount(BigDecimal.ZERO);
        landlord2.setCreatedAt(LocalDateTime.now());
        landlord2.setUpdatedAt(LocalDateTime.now());

        memoryStore.getLandlords().put(landlord1.getId(), landlord1);
        memoryStore.getLandlords().put(landlord2.getId(), landlord2);

        log.info("已初始化2个房东数据");
    }

    private void initializeHouses() {
        Landlord landlord1 = memoryStore.getLandlords().values().stream()
                .filter(l -> l.getName().equals("张三"))
                .findFirst()
                .orElse(null);
        Landlord landlord2 = memoryStore.getLandlords().values().stream()
                .filter(l -> l.getName().equals("李四"))
                .findFirst()
                .orElse(null);

        if (landlord1 != null) {
            House house1 = new House();
            house1.setId(IdGenerator.generateId());
            house1.setLandlordId(landlord1.getId());
            house1.setName("温馨一居室公寓");
            house1.setType("一居室");
            house1.setMaxGuests(2);
            house1.setCleaningDurationMinutes(120);
            house1.setDepositAmount(new BigDecimal("500.00"));
            house1.setDailyPrice(new BigDecimal("299.00"));
            house1.setAddress("北京市朝阳区建国路88号");
            house1.setDescription("位于市中心的温馨一居室，配套设施齐全，交通便利");
            house1.setStatus(HouseStatus.AVAILABLE);
            house1.setBadReviewCount(0);
            house1.setCreatedAt(LocalDateTime.now());
            house1.setUpdatedAt(LocalDateTime.now());

            House house2 = new House();
            house2.setId(IdGenerator.generateId());
            house2.setLandlordId(landlord1.getId());
            house2.setName("豪华两居室套房");
            house2.setType("两居室");
            house2.setMaxGuests(4);
            house2.setCleaningDurationMinutes(180);
            house2.setDepositAmount(new BigDecimal("1000.00"));
            house2.setDailyPrice(new BigDecimal("499.00"));
            house2.setAddress("北京市海淀区中关村大街1号");
            house2.setDescription("豪华两居室，适合家庭入住，临近地铁站");
            house2.setStatus(HouseStatus.AVAILABLE);
            house2.setBadReviewCount(0);
            house2.setCreatedAt(LocalDateTime.now());
            house2.setUpdatedAt(LocalDateTime.now());

            memoryStore.getHouses().put(house1.getId(), house1);
            memoryStore.getHouses().put(house2.getId(), house2);
        }

        if (landlord2 != null) {
            House house3 = new House();
            house3.setId(IdGenerator.generateId());
            house3.setLandlordId(landlord2.getId());
            house3.setName("复古文艺loft");
            house3.setType("loft");
            house3.setMaxGuests(3);
            house3.setCleaningDurationMinutes(150);
            house3.setDepositAmount(new BigDecimal("800.00"));
            house3.setDailyPrice(new BigDecimal("399.00"));
            house3.setAddress("北京市西城区南锣鼓巷");
            house3.setDescription("复古文艺风格loft，位于老北京胡同，体验地道北京生活");
            house3.setStatus(HouseStatus.AVAILABLE);
            house3.setBadReviewCount(0);
            house3.setCreatedAt(LocalDateTime.now());
            house3.setUpdatedAt(LocalDateTime.now());

            memoryStore.getHouses().put(house3.getId(), house3);
        }

        log.info("已初始化3个房源数据");
    }
}
