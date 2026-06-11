package com.lab.chem.requisition.service.impl;

import com.lab.chem.common.enums.ApprovalStatus;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.requisition.domain.RequisitionOrder;
import com.lab.chem.requisition.repository.RequisitionOrderRepository;
import com.lab.chem.requisition.service.ApprovalService;
import com.lab.chem.requisition.service.DualPersonLockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    private final RequisitionOrderRepository orderRepository;
    private final DualPersonLockService dualPersonLockService;

    @Override
    @Transactional
    public RequisitionOrder approveByAdvisor(Long orderId, String advisorId, String comment) {
        RequisitionOrder order = findOrder(orderId);
        if (order.getStatus() != ApprovalStatus.PENDING_ADVISOR) {
            throw new BusinessException("当前状态不允许指导老师审批: " + order.getStatus());
        }
        order.setStatus(ApprovalStatus.PENDING_ADMIN);
        order.setAdvisorId(advisorId);
        order.setApprovalComment(comment);
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public RequisitionOrder approveByAdmin(Long orderId, String adminId, String comment) {
        RequisitionOrder order = findOrder(orderId);
        if (order.getStatus() != ApprovalStatus.PENDING_ADMIN) {
            throw new BusinessException("当前状态不允许管理员审批: " + order.getStatus());
        }
        order.setStatus(ApprovalStatus.APPROVED);
        order.setAdminId(adminId);
        order.setApprovalComment(comment);

        if (order.isRequiresDualPerson()) {
            dualPersonLockService.initDualPersonVerification(orderId);
        }
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public RequisitionOrder reject(Long orderId, String rejectorId, String reason) {
        RequisitionOrder order = findOrder(orderId);
        if (order.getStatus() != ApprovalStatus.PENDING_ADVISOR && order.getStatus() != ApprovalStatus.PENDING_ADMIN) {
            throw new BusinessException("当前状态不允许驳回: " + order.getStatus());
        }
        order.setStatus(ApprovalStatus.REJECTED);
        order.setRejectReason(reason);
        return orderRepository.save(order);
    }

    private RequisitionOrder findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("领用单不存在: " + orderId));
    }
}
