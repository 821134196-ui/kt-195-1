package com.lab.chem.procurement.service.impl;

import cn.hutool.core.util.IdUtil;
import com.lab.chem.common.enums.ProcurementStatus;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.procurement.domain.InquiryItem;
import com.lab.chem.procurement.domain.InquiryOrder;
import com.lab.chem.procurement.dto.InquiryItemRequest;
import com.lab.chem.procurement.dto.QuotationRequest;
import com.lab.chem.procurement.repository.InquiryItemRepository;
import com.lab.chem.procurement.repository.InquiryOrderRepository;
import com.lab.chem.procurement.service.InquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InquiryServiceImpl implements InquiryService {

    private final InquiryOrderRepository inquiryOrderRepository;
    private final InquiryItemRepository inquiryItemRepository;

    @Override
    @Transactional
    public InquiryOrder createInquiryOrder(String title, String notes, List<InquiryItemRequest> items) {
        InquiryOrder order = new InquiryOrder();
        order.setOrderNo("INQ-" + IdUtil.getSnowflakeNextIdStr());
        order.setTitle(title);
        order.setStatus(ProcurementStatus.INQUIRY_CREATED);
        order.setNotes(notes);
        inquiryOrderRepository.save(order);

        for (InquiryItemRequest req : items) {
            InquiryItem item = new InquiryItem();
            item.setOrderId(order.getId());
            item.setMaterialId(req.getMaterialId());
            item.setMaterialName(req.getMaterialName());
            item.setQuantity(req.getQuantity());
            item.setUnit(req.getUnit());
            item.setSuggestionId(req.getSuggestionId());
            inquiryItemRepository.save(item);
        }

        return order;
    }

    @Override
    public InquiryOrder getInquiryOrderById(Long id) {
        return inquiryOrderRepository.findById(id)
                .filter(o -> !o.getDeleted())
                .orElseThrow(() -> new BusinessException("询价单不存在: " + id));
    }

    @Override
    @Transactional
    public InquiryItem addItemToOrder(Long orderId, InquiryItemRequest itemRequest) {
        InquiryOrder order = getInquiryOrderById(orderId);
        if (order.getStatus() != ProcurementStatus.INQUIRY_CREATED) {
            throw new BusinessException("仅INQUIRY_CREATED状态的询价单可添加项目");
        }
        InquiryItem item = new InquiryItem();
        item.setOrderId(orderId);
        item.setMaterialId(itemRequest.getMaterialId());
        item.setMaterialName(itemRequest.getMaterialName());
        item.setQuantity(itemRequest.getQuantity());
        item.setUnit(itemRequest.getUnit());
        item.setSuggestionId(itemRequest.getSuggestionId());
        return inquiryItemRepository.save(item);
    }

    @Override
    @Transactional
    public void removeItem(Long itemId) {
        InquiryItem item = inquiryItemRepository.findById(itemId)
                .orElseThrow(() -> new BusinessException("询价项目不存在: " + itemId));
        InquiryOrder order = getInquiryOrderById(item.getOrderId());
        if (order.getStatus() != ProcurementStatus.INQUIRY_CREATED) {
            throw new BusinessException("仅INQUIRY_CREATED状态的询价单可删除项目");
        }
        inquiryItemRepository.delete(item);
    }

    @Override
    @Transactional
    public InquiryItem submitQuotation(Long itemId, QuotationRequest request) {
        InquiryItem item = inquiryItemRepository.findById(itemId)
                .orElseThrow(() -> new BusinessException("询价项目不存在: " + itemId));
        InquiryOrder order = getInquiryOrderById(item.getOrderId());
        if (order.getStatus() != ProcurementStatus.INQUIRY_CREATED) {
            throw new BusinessException("仅INQUIRY_CREATED状态的询价单可报价");
        }
        item.setQuotedPrice(request.getQuotedPrice());
        item.setQuotedBy(request.getQuotedBy());
        inquiryItemRepository.save(item);

        List<InquiryItem> allItems = inquiryItemRepository.findByOrderId(order.getId());
        boolean allQuoted = allItems.stream().allMatch(i -> i.getQuotedPrice() != null);
        if (allQuoted) {
            order.setStatus(ProcurementStatus.QUOTED);
            BigDecimal total = allItems.stream()
                    .map(i -> i.getQuotedPrice().multiply(i.getQuantity()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            order.setTotalAmount(total);
            inquiryOrderRepository.save(order);
        }

        return item;
    }

    @Override
    @Transactional
    public InquiryOrder confirmOrder(Long orderId) {
        InquiryOrder order = getInquiryOrderById(orderId);
        if (order.getStatus() != ProcurementStatus.QUOTED) {
            throw new BusinessException("仅QUOTED状态的询价单可确认下单");
        }
        order.setStatus(ProcurementStatus.ORDERED);
        return inquiryOrderRepository.save(order);
    }

    @Override
    @Transactional
    public InquiryOrder cancelOrder(Long orderId) {
        InquiryOrder order = getInquiryOrderById(orderId);
        if (order.getStatus() == ProcurementStatus.ORDERED || order.getStatus() == ProcurementStatus.DELIVERED) {
            throw new BusinessException("已下单或已到货的询价单不可取消");
        }
        order.setStatus(ProcurementStatus.CANCELLED);
        return inquiryOrderRepository.save(order);
    }
}
