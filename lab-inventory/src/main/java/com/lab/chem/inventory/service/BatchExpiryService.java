package com.lab.chem.inventory.service;

import com.lab.chem.inventory.domain.InventoryBatch;

import java.util.List;

public interface BatchExpiryService {

    int checkAndLockExpiredBatches();

    int markExpiringSoon();

    InventoryBatch unlockBatch(Long batchId);

    List<InventoryBatch> getExpiringBatches(int days);
}
