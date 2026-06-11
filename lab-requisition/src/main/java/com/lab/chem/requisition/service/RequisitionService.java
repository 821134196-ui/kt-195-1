package com.lab.chem.requisition.service;

import com.lab.chem.common.domain.PageResult;
import com.lab.chem.requisition.domain.RequisitionOrder;
import com.lab.chem.requisition.dto.CreateRequisitionRequest;
import com.lab.chem.requisition.dto.RequisitionSearchQuery;

public interface RequisitionService {

    RequisitionOrder createRequisition(CreateRequisitionRequest request);

    RequisitionOrder getRequisitionById(Long id);

    PageResult<RequisitionOrder> searchRequisitions(RequisitionSearchQuery query);

    RequisitionOrder cancelRequisition(Long id, String operatorId);

    RequisitionOrder fulfillRequisition(Long orderId);
}
