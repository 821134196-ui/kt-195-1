package com.lab.chem.inventory.service.impl;

import com.lab.chem.common.enums.AlertLevel;
import com.lab.chem.common.enums.AlertType;
import com.lab.chem.common.enums.BatchStatus;
import com.lab.chem.inventory.domain.InventoryBatch;
import com.lab.chem.inventory.dto.StockAlertDTO;
import com.lab.chem.inventory.repository.InventoryBatchRepository;
import com.lab.chem.inventory.service.StockAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockAlertServiceImpl implements StockAlertService {

    private static final BigDecimal LOW_STOCK_THRESHOLD = BigDecimal.valueOf(10);

    private final InventoryBatchRepository batchRepository;

    @Override
    public List<StockAlertDTO> checkLowStock() {
        List<InventoryBatch> normalBatches = batchRepository.findByStatus(BatchStatus.NORMAL);
        List<InventoryBatch> expiringBatches = batchRepository.findByStatus(BatchStatus.EXPIRING_SOON);

        java.util.Map<Long, BigDecimal> materialQuantities = new java.util.HashMap<>();
        for (InventoryBatch batch : normalBatches) {
            materialQuantities.merge(batch.getMaterialId(), batch.getQuantity(), BigDecimal::add);
        }
        for (InventoryBatch batch : expiringBatches) {
            materialQuantities.merge(batch.getMaterialId(), batch.getQuantity(), BigDecimal::add);
        }

        List<StockAlertDTO> alerts = new ArrayList<>();
        for (java.util.Map.Entry<Long, BigDecimal> entry : materialQuantities.entrySet()) {
            if (entry.getValue().compareTo(LOW_STOCK_THRESHOLD) <= 0) {
                AlertLevel level = entry.getValue().compareTo(BigDecimal.ZERO) == 0
                        ? AlertLevel.CRITICAL : AlertLevel.WARNING;
                alerts.add(new StockAlertDTO(
                        entry.getKey(),
                        entry.getValue(),
                        LOW_STOCK_THRESHOLD,
                        AlertType.LOW_STOCK,
                        level,
                        "物料ID " + entry.getKey() + " 库存不足，当前数量: " + entry.getValue()
                ));
            }
        }
        return alerts;
    }

    @Override
    public List<StockAlertDTO> generateAlerts() {
        return checkLowStock();
    }
}
