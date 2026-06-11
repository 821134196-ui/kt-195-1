package com.lab.chem.inventory.service.impl;

import com.lab.chem.common.enums.BatchStatus;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.inventory.domain.InventoryBatch;
import com.lab.chem.inventory.repository.InventoryBatchRepository;
import com.lab.chem.inventory.service.BatchExpiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BatchExpiryServiceImpl implements BatchExpiryService {

    private final InventoryBatchRepository batchRepository;

    @Override
    @Transactional
    public int checkAndLockExpiredBatches() {
        LocalDate today = LocalDate.now();
        List<InventoryBatch> expiredBatches = batchRepository.findByExpiryDateBefore(today);
        int count = 0;
        for (InventoryBatch batch : expiredBatches) {
            if (batch.getStatus() != BatchStatus.EXPIRED_LOCKED && batch.getStatus() != BatchStatus.CONSUMED) {
                batch.setStatus(BatchStatus.EXPIRED_LOCKED);
                batchRepository.save(batch);
                count++;
            }
        }
        return count;
    }

    @Override
    @Transactional
    public int markExpiringSoon() {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(30);
        List<InventoryBatch> expiringBatches = batchRepository.findByExpiryDateBetween(today, threshold);
        int count = 0;
        for (InventoryBatch batch : expiringBatches) {
            if (batch.getStatus() == BatchStatus.NORMAL) {
                batch.setStatus(BatchStatus.EXPIRING_SOON);
                batchRepository.save(batch);
                count++;
            }
        }
        return count;
    }

    @Override
    @Transactional
    public InventoryBatch unlockBatch(Long batchId) {
        InventoryBatch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new BusinessException("批次不存在: " + batchId));

        if (batch.getStatus() != BatchStatus.EXPIRED_LOCKED) {
            throw new BusinessException("批次状态不是过期锁定，无需解锁");
        }

        if (batch.getExpiryDate() != null && !batch.getExpiryDate().isAfter(LocalDate.now())) {
            batch.setStatus(BatchStatus.EXPIRING_SOON);
        } else {
            batch.setStatus(BatchStatus.NORMAL);
        }
        return batchRepository.save(batch);
    }

    @Override
    public List<InventoryBatch> getExpiringBatches(int days) {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(days);
        return batchRepository.findByExpiryDateBetween(today, threshold);
    }
}
