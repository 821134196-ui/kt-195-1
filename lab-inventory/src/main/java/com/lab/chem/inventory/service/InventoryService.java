package com.lab.chem.inventory.service;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.inventory.domain.InventoryBatch;
import com.lab.chem.inventory.dto.InboundRequest;
import com.lab.chem.inventory.dto.OutboundRequest;
import com.lab.chem.inventory.dto.TransferRequest;

import java.util.List;

public interface InventoryService {

    InventoryBatch inbound(InboundRequest request);

    InventoryBatch outbound(OutboundRequest request);

    InventoryBatch transfer(TransferRequest request);

    InventoryBatch getBatchById(Long id);

    List<InventoryBatch> getBatchesByMaterial(Long materialId);

    PageResult<InventoryBatch> searchBatches(com.lab.chem.inventory.dto.BatchSearchRequest searchRequest, PageQuery pageQuery);
}
