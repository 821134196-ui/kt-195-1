package com.lab.chem.requisition.service;

import com.lab.chem.requisition.domain.RequisitionOrder;

public interface ApprovalService {

    RequisitionOrder approveByAdvisor(Long orderId, String advisorId, String comment);

    RequisitionOrder approveByAdmin(Long orderId, String adminId, String comment);

    RequisitionOrder reject(Long orderId, String rejectorId, String reason);
}
