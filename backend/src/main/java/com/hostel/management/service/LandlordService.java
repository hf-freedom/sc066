package com.hostel.management.service;

import com.hostel.management.entity.Landlord;
import com.hostel.management.enums.LandlordCreditStatus;
import com.hostel.management.store.MemoryStore;
import com.hostel.management.utils.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class LandlordService {

    @Autowired
    private MemoryStore memoryStore;

    public Landlord createLandlord(Landlord landlord) {
        landlord.setId(IdGenerator.generateId());
        landlord.setCreditStatus(LandlordCreditStatus.GOOD);
        landlord.setPendingSettlementAmount(BigDecimal.ZERO);
        landlord.setSettledAmount(BigDecimal.ZERO);
        landlord.setCreatedAt(LocalDateTime.now());
        landlord.setUpdatedAt(LocalDateTime.now());

        memoryStore.getLandlords().put(landlord.getId(), landlord);
        log.info("创建房东成功: id={}, name={}", landlord.getId(), landlord.getName());
        return landlord;
    }

    public Landlord getLandlordById(String id) {
        return memoryStore.getLandlords().get(id);
    }

    public List<Landlord> getAllLandlords() {
        return new ArrayList<>(memoryStore.getLandlords().values());
    }

    public Landlord updateLandlord(String id, Landlord updatedLandlord) {
        Landlord existing = memoryStore.getLandlords().get(id);
        if (existing == null) {
            return null;
        }

        if (updatedLandlord.getName() != null) {
            existing.setName(updatedLandlord.getName());
        }
        if (updatedLandlord.getPhone() != null) {
            existing.setPhone(updatedLandlord.getPhone());
        }
        if (updatedLandlord.getEmail() != null) {
            existing.setEmail(updatedLandlord.getEmail());
        }
        if (updatedLandlord.getIdCard() != null) {
            existing.setIdCard(updatedLandlord.getIdCard());
        }
        if (updatedLandlord.getSplitRatio() != null) {
            existing.setSplitRatio(updatedLandlord.getSplitRatio());
        }
        if (updatedLandlord.getSettlementAccount() != null) {
            existing.setSettlementAccount(updatedLandlord.getSettlementAccount());
        }
        if (updatedLandlord.getSettlementAccountName() != null) {
            existing.setSettlementAccountName(updatedLandlord.getSettlementAccountName());
        }
        if (updatedLandlord.getCreditStatus() != null) {
            existing.setCreditStatus(updatedLandlord.getCreditStatus());
        }

        existing.setUpdatedAt(LocalDateTime.now());
        log.info("更新房东信息成功: id={}", id);
        return existing;
    }

    public boolean deleteLandlord(String id) {
        if (memoryStore.getLandlords().containsKey(id)) {
            memoryStore.getLandlords().remove(id);
            log.info("删除房东成功: id={}", id);
            return true;
        }
        return false;
    }

    public void addPendingSettlement(String landlordId, BigDecimal amount) {
        Landlord landlord = memoryStore.getLandlords().get(landlordId);
        if (landlord != null) {
            landlord.setPendingSettlementAmount(
                    landlord.getPendingSettlementAmount().add(amount)
            );
            landlord.setUpdatedAt(LocalDateTime.now());
            log.info("房东待结算金额增加: landlordId={}, amount={}", landlordId, amount);
        }
    }

    public void deductPendingSettlement(String landlordId, BigDecimal amount) {
        Landlord landlord = memoryStore.getLandlords().get(landlordId);
        if (landlord != null) {
            landlord.setPendingSettlementAmount(
                    landlord.getPendingSettlementAmount().subtract(amount)
            );
            landlord.setUpdatedAt(LocalDateTime.now());
            log.info("房东待结算金额扣除: landlordId={}, amount={}", landlordId, amount);
        }
    }

    public void settleAmount(String landlordId, BigDecimal amount) {
        Landlord landlord = memoryStore.getLandlords().get(landlordId);
        if (landlord != null) {
            landlord.setPendingSettlementAmount(
                    landlord.getPendingSettlementAmount().subtract(amount)
            );
            landlord.setSettledAmount(
                    landlord.getSettledAmount().add(amount)
            );
            landlord.setUpdatedAt(LocalDateTime.now());
            log.info("房东结算完成: landlordId={}, amount={}", landlordId, amount);
        }
    }
}
