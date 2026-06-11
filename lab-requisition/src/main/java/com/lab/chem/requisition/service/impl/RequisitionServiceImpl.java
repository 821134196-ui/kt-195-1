package com.lab.chem.requisition.service.impl;

import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.ApprovalStatus;
import com.lab.chem.common.enums.DualPersonState;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.common.util.BarcodeUtil;
import com.lab.chem.requisition.domain.RequisitionItem;
import com.lab.chem.requisition.domain.RequisitionOrder;
import com.lab.chem.requisition.dto.CreateRequisitionRequest;
import com.lab.chem.requisition.dto.RequisitionItemDTO;
import com.lab.chem.requisition.dto.RequisitionSearchQuery;
import com.lab.chem.requisition.repository.RequisitionItemRepository;
import com.lab.chem.requisition.repository.RequisitionOrderRepository;
import com.lab.chem.requisition.service.RequisitionLimitService;
import com.lab.chem.requisition.service.RequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RequisitionServiceImpl implements RequisitionService {

    private final RequisitionOrderRepository orderRepository;
    private final RequisitionItemRepository itemRepository;
    private final RequisitionLimitService limitService;

    @Override
    @Transactional
    public RequisitionOrder createRequisition(CreateRequisitionRequest request) {
        RequisitionOrder order = new RequisitionOrder();
        order.setOrderNo(BarcodeUtil.generateRequisitionBarcode());
        order.setApplicantId(request.getApplicantId());
        order.setApplicantName(request.getApplicantName());
        order.setStatus(ApprovalStatus.PENDING_ADVISOR);
        order.setHazardous(false);
        order.setRequiresDualPerson(false);
        order.setDualPersonState(DualPersonState.INIT);

        RequisitionOrder savedOrder = orderRepository.save(order);

        List<RequisitionItem> items = new ArrayList<>();
        for (RequisitionItemDTO dto : request.getItems()) {
            limitService.checkAndIncrementLimit(dto.getMaterialId(), request.getApplicantId(), dto.getQuantity());

            RequisitionItem item = new RequisitionItem();
            item.setOrderId(savedOrder.getId());
            item.setMaterialId(dto.getMaterialId());
            item.setMaterialName(dto.getMaterialName());
            item.setQuantity(dto.getQuantity());
            item.setUnit(dto.getUnit());
            item.setBatchId(dto.getBatchId());
            items.add(item);
        }
        itemRepository.saveAll(items);

        savedOrder.setHazardous(determineHazardous(items));
        if (savedOrder.isHazardous()) {
            savedOrder.setRequiresDualPerson(true);
        }
        return orderRepository.save(savedOrder);
    }

    @Override
    public RequisitionOrder getRequisitionById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("领用单不存在: " + id));
    }

    @Override
    public PageResult<RequisitionOrder> searchRequisitions(RequisitionSearchQuery query) {
        Sort sort = Sort.by(
                "DESC".equalsIgnoreCase(query.getSortDir()) ? Sort.Direction.DESC : Sort.Direction.ASC,
                query.getSortBy()
        );
        PageRequest pageRequest = PageRequest.of(query.getPageNum() - 1, query.getPageSize(), sort);

        Page<RequisitionOrder> page = orderRepository.search(
                query.getStatus(),
                query.getIsHazardous(),
                query.getApplicantId(),
                query.getKeyword(),
                pageRequest
        );
        return PageResult.of(page.getTotalElements(), query.getPageNum(), query.getPageSize(), page.getContent());
    }

    @Override
    @Transactional
    public RequisitionOrder cancelRequisition(Long id, String operatorId) {
        RequisitionOrder order = getRequisitionById(id);
        if (order.getStatus() == ApprovalStatus.APPROVED || order.getStatus() == ApprovalStatus.CANCELLED) {
            throw new BusinessException("当前状态不允许取消: " + order.getStatus());
        }
        if (!order.getApplicantId().equals(operatorId)) {
            throw new BusinessException("只有申请人才能取消领用单");
        }
        order.setStatus(ApprovalStatus.CANCELLED);
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public RequisitionOrder fulfillRequisition(Long orderId) {
        RequisitionOrder order = getRequisitionById(orderId);
        if (order.getStatus() != ApprovalStatus.APPROVED) {
            throw new BusinessException("只有已审批通过的领用单才能执行领取: " + order.getStatus());
        }
        if (order.isRequiresDualPerson() && order.getDualPersonState() != DualPersonState.UNLOCKED) {
            throw new BusinessException("危化品领用需要双人双锁解锁后才能领取");
        }

        List<RequisitionItem> items = itemRepository.findByOrderId(orderId);
        for (RequisitionItem item : items) {
            item.setFulfilledQuantity(item.getQuantity());
        }
        itemRepository.saveAll(items);
        return order;
    }

    private boolean determineHazardous(List<RequisitionItem> items) {
        return items.stream().anyMatch(i ->
                i.getMaterialName() != null &&
                (i.getMaterialName().contains("危化品") || i.getMaterialName().contains("易制毒") ||
                 i.getMaterialName().contains("易制爆") || i.getMaterialName().contains("剧毒"))
        );
    }
}
