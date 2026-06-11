package com.lab.chem.inventory.service.impl;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.BatchStatus;
import com.lab.chem.common.enums.MovementType;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.common.util.BarcodeUtil;
import com.lab.chem.inventory.domain.InventoryBatch;
import com.lab.chem.inventory.domain.StockMovement;
import com.lab.chem.inventory.domain.StorageLocation;
import com.lab.chem.inventory.dto.BatchSearchRequest;
import com.lab.chem.inventory.dto.InboundRequest;
import com.lab.chem.inventory.dto.OutboundRequest;
import com.lab.chem.inventory.dto.TransferRequest;
import com.lab.chem.inventory.repository.InventoryBatchRepository;
import com.lab.chem.inventory.repository.StockMovementRepository;
import com.lab.chem.inventory.repository.StorageLocationRepository;
import com.lab.chem.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryBatchRepository batchRepository;
    private final StockMovementRepository movementRepository;
    private final StorageLocationRepository locationRepository;

    @Override
    @Transactional
    public InventoryBatch inbound(InboundRequest request) {
        if (request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("入库数量必须大于0");
        }

        if (request.getStorageLocationId() != null) {
            StorageLocation location = locationRepository.findById(request.getStorageLocationId())
                    .orElseThrow(() -> new BusinessException("库位不存在: " + request.getStorageLocationId()));
            updateLocationUsage(location, request.getQuantity());
        }

        InventoryBatch batch = new InventoryBatch();
        batch.setMaterialId(request.getMaterialId());
        batch.setBatchNo(request.getBatchNo());
        batch.setBarcode(BarcodeUtil.generateBatchBarcode());
        batch.setQuantity(request.getQuantity());
        batch.setUnit(request.getUnit());
        batch.setManufactureDate(request.getManufactureDate());
        batch.setExpiryDate(request.getExpiryDate());
        batch.setStatus(determineInitialStatus(request.getExpiryDate()));
        batch.setStorageLocationId(request.getStorageLocationId());
        batch.setSupplierId(request.getSupplierId());
        batch.setPurchasePrice(request.getPurchasePrice());
        batch.setNotes(request.getNotes());
        batch = batchRepository.save(batch);

        StockMovement movement = new StockMovement();
        movement.setMovementNo(BarcodeUtil.generateMovementBarcode());
        movement.setMovementType(MovementType.INBOUND);
        movement.setMaterialId(request.getMaterialId());
        movement.setBatchId(batch.getId());
        movement.setToLocationId(request.getStorageLocationId());
        movement.setQuantity(request.getQuantity());
        movement.setOperatorId("system");
        movement.setReason("入库");
        movementRepository.save(movement);

        return batch;
    }

    @Override
    @Transactional
    public InventoryBatch outbound(OutboundRequest request) {
        if (request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("出库数量必须大于0");
        }

        InventoryBatch batch = batchRepository.findById(request.getBatchId())
                .orElseThrow(() -> new BusinessException("批次不存在: " + request.getBatchId()));

        if (batch.getStatus() == BatchStatus.EXPIRED_LOCKED) {
            throw new BusinessException("批次已过期锁定，无法出库");
        }

        if (batch.getQuantity().compareTo(request.getQuantity()) < 0) {
            throw new BusinessException("库存不足，当前数量: " + batch.getQuantity() + "，申请数量: " + request.getQuantity());
        }

        batch.setQuantity(batch.getQuantity().subtract(request.getQuantity()));
        if (batch.getQuantity().compareTo(BigDecimal.ZERO) == 0) {
            batch.setStatus(BatchStatus.CONSUMED);
        }
        batch = batchRepository.save(batch);

        if (batch.getStorageLocationId() != null) {
            StorageLocation location = locationRepository.findById(batch.getStorageLocationId())
                    .orElse(null);
            if (location != null) {
                updateLocationUsage(location, request.getQuantity().negate());
            }
        }

        StockMovement movement = new StockMovement();
        movement.setMovementNo(BarcodeUtil.generateMovementBarcode());
        movement.setMovementType(MovementType.OUTBOUND);
        movement.setMaterialId(batch.getMaterialId());
        movement.setBatchId(batch.getId());
        movement.setFromLocationId(batch.getStorageLocationId());
        movement.setQuantity(request.getQuantity());
        movement.setOperatorId(request.getOperatorId());
        movement.setReason(request.getReason());
        movement.setRequisitionOrderId(request.getRequisitionOrderId());
        movementRepository.save(movement);

        return batch;
    }

    @Override
    @Transactional
    public InventoryBatch transfer(TransferRequest request) {
        if (request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("调拨数量必须大于0");
        }

        InventoryBatch batch = batchRepository.findById(request.getBatchId())
                .orElseThrow(() -> new BusinessException("批次不存在: " + request.getBatchId()));

        if (batch.getStatus() == BatchStatus.EXPIRED_LOCKED) {
            throw new BusinessException("批次已过期锁定，无法调拨");
        }

        if (batch.getQuantity().compareTo(request.getQuantity()) < 0) {
            throw new BusinessException("库存不足，当前数量: " + batch.getQuantity() + "，申请数量: " + request.getQuantity());
        }

        StorageLocation fromLocation = locationRepository.findById(request.getFromLocationId())
                .orElseThrow(() -> new BusinessException("原库位不存在: " + request.getFromLocationId()));
        StorageLocation toLocation = locationRepository.findById(request.getToLocationId())
                .orElseThrow(() -> new BusinessException("目标库位不存在: " + request.getToLocationId()));

        updateLocationUsage(fromLocation, request.getQuantity().negate());
        updateLocationUsage(toLocation, request.getQuantity());

        batch.setStorageLocationId(request.getToLocationId());
        batchRepository.save(batch);

        StockMovement movement = new StockMovement();
        movement.setMovementNo(BarcodeUtil.generateMovementBarcode());
        movement.setMovementType(MovementType.TRANSFER);
        movement.setMaterialId(batch.getMaterialId());
        movement.setBatchId(batch.getId());
        movement.setFromLocationId(request.getFromLocationId());
        movement.setToLocationId(request.getToLocationId());
        movement.setQuantity(request.getQuantity());
        movement.setOperatorId(request.getOperatorId());
        movement.setReason(request.getReason());
        movementRepository.save(movement);

        return batch;
    }

    @Override
    public InventoryBatch getBatchById(Long id) {
        return batchRepository.findById(id)
                .orElseThrow(() -> new BusinessException("批次不存在: " + id));
    }

    @Override
    public List<InventoryBatch> getBatchesByMaterial(Long materialId) {
        return batchRepository.findByMaterialId(materialId);
    }

    @Override
    public PageResult<InventoryBatch> searchBatches(BatchSearchRequest searchRequest, PageQuery pageQuery) {
        Sort sort = Sort.by(Sort.Direction.fromString(pageQuery.getSortDir()), pageQuery.getSortBy());
        PageRequest pageRequest = PageRequest.of(pageQuery.getPageNum() - 1, pageQuery.getPageSize(), sort);

        Page<InventoryBatch> page = batchRepository.search(
                searchRequest.getKeyword(),
                searchRequest.getStatus(),
                searchRequest.getMaterialId(),
                pageRequest
        );

        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    private BatchStatus determineInitialStatus(LocalDate expiryDate) {
        if (expiryDate == null) {
            return BatchStatus.NORMAL;
        }
        LocalDate today = LocalDate.now();
        if (expiryDate.isBefore(today)) {
            return BatchStatus.EXPIRED_LOCKED;
        }
        if (!expiryDate.isAfter(today.plusDays(30))) {
            return BatchStatus.EXPIRING_SOON;
        }
        return BatchStatus.NORMAL;
    }

    private void updateLocationUsage(StorageLocation location, BigDecimal delta) {
        BigDecimal current = location.getCurrentUsage() != null ? location.getCurrentUsage() : BigDecimal.ZERO;
        BigDecimal newUsage = current.add(delta);
        if (newUsage.compareTo(BigDecimal.ZERO) < 0) {
            newUsage = BigDecimal.ZERO;
        }
        location.setCurrentUsage(newUsage);
        if (location.getCapacity() != null && newUsage.compareTo(location.getCapacity()) > 0) {
            throw new BusinessException("库位容量不足，库位: " + location.getCode() + "，容量: " + location.getCapacity());
        }
        locationRepository.save(location);
    }
}
