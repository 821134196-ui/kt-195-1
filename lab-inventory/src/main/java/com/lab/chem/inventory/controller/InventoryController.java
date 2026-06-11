package com.lab.chem.inventory.controller;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.domain.R;
import com.lab.chem.inventory.domain.InventoryBatch;
import com.lab.chem.inventory.dto.BatchSearchRequest;
import com.lab.chem.inventory.dto.InboundRequest;
import com.lab.chem.inventory.dto.OutboundRequest;
import com.lab.chem.inventory.dto.TransferRequest;
import com.lab.chem.inventory.service.BatchExpiryService;
import com.lab.chem.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final BatchExpiryService batchExpiryService;

    @PostMapping("/inbound")
    public R<InventoryBatch> inbound(@Valid @RequestBody InboundRequest request) {
        return R.ok(inventoryService.inbound(request));
    }

    @PostMapping("/outbound")
    public R<InventoryBatch> outbound(@Valid @RequestBody OutboundRequest request) {
        return R.ok(inventoryService.outbound(request));
    }

    @PostMapping("/transfer")
    public R<InventoryBatch> transfer(@Valid @RequestBody TransferRequest request) {
        return R.ok(inventoryService.transfer(request));
    }

    @GetMapping("/batches/{id}")
    public R<InventoryBatch> getBatchById(@PathVariable Long id) {
        return R.ok(inventoryService.getBatchById(id));
    }

    @GetMapping("/batches/material/{materialId}")
    public R<List<InventoryBatch>> getBatchesByMaterial(@PathVariable Long materialId) {
        return R.ok(inventoryService.getBatchesByMaterial(materialId));
    }

    @GetMapping("/batches/expiring")
    public R<List<InventoryBatch>> getExpiringBatches(
            @RequestParam(defaultValue = "30") int days) {
        return R.ok(batchExpiryService.getExpiringBatches(days));
    }

    @GetMapping("/search")
    public R<PageResult<InventoryBatch>> searchBatches(BatchSearchRequest searchRequest, PageQuery pageQuery) {
        return R.ok(inventoryService.searchBatches(searchRequest, pageQuery));
    }

    @PostMapping("/batches/{id}/unlock")
    public R<InventoryBatch> unlockBatch(@PathVariable Long id) {
        return R.ok(batchExpiryService.unlockBatch(id));
    }
}
