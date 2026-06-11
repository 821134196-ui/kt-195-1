package com.lab.chem.procurement.service.impl;

import cn.hutool.core.util.IdUtil;
import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.ProcurementStatus;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.procurement.domain.InquiryItem;
import com.lab.chem.procurement.domain.InquiryOrder;
import com.lab.chem.procurement.domain.ProcurementSuggestion;
import com.lab.chem.procurement.dto.MaterialStockInfo;
import com.lab.chem.procurement.repository.InquiryItemRepository;
import com.lab.chem.procurement.repository.InquiryOrderRepository;
import com.lab.chem.procurement.repository.ProcurementSuggestionRepository;
import com.lab.chem.procurement.service.ProcurementSuggestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProcurementSuggestionServiceImpl implements ProcurementSuggestionService {

    private final ProcurementSuggestionRepository suggestionRepository;
    private final InquiryOrderRepository inquiryOrderRepository;
    private final InquiryItemRepository inquiryItemRepository;

    @Override
    @Transactional
    public List<ProcurementSuggestion> generateSuggestions(List<MaterialStockInfo> materialStockInfos) {
        List<ProcurementSuggestion> created = new ArrayList<>();
        for (MaterialStockInfo info : materialStockInfos) {
            if (info.getCurrentStock().compareTo(info.getSafetyStock()) < 0) {
                if (suggestionRepository.existsByMaterialIdAndStatus(info.getMaterialId(), ProcurementStatus.SUGGESTED)) {
                    continue;
                }
                ProcurementSuggestion suggestion = new ProcurementSuggestion();
                suggestion.setMaterialId(info.getMaterialId());
                suggestion.setMaterialName(info.getMaterialName());
                suggestion.setCasNumber(info.getCasNumber());
                suggestion.setCurrentStock(info.getCurrentStock());
                suggestion.setSafetyStock(info.getSafetyStock());
                BigDecimal suggestedQty = info.getSafetyStock().subtract(info.getCurrentStock());
                suggestion.setSuggestedQuantity(suggestedQty);
                suggestion.setReason("库存不足：当前库存 " + info.getCurrentStock() + " 低于安全库存 " + info.getSafetyStock());
                suggestion.setStatus(ProcurementStatus.SUGGESTED);
                suggestion.setPriority(info.getPriority());
                created.add(suggestionRepository.save(suggestion));
            }
        }
        return created;
    }

    @Override
    public PageResult<ProcurementSuggestion> getSuggestions(PageQuery pageQuery) {
        Sort sort = Sort.by(Sort.Direction.fromString(pageQuery.getSortDir()), pageQuery.getSortBy());
        PageRequest pageRequest = PageRequest.of(pageQuery.getPageNum() - 1, pageQuery.getPageSize(), sort);
        Page<ProcurementSuggestion> page = suggestionRepository.findByDeletedFalse(pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    public ProcurementSuggestion getSuggestionById(Long id) {
        return suggestionRepository.findById(id)
                .filter(s -> !s.getDeleted())
                .orElseThrow(() -> new BusinessException("采购建议不存在: " + id));
    }

    @Override
    @Transactional
    public void cancelSuggestion(Long id) {
        ProcurementSuggestion suggestion = getSuggestionById(id);
        if (suggestion.getStatus() != ProcurementStatus.SUGGESTED) {
            throw new BusinessException("仅SUGGESTED状态的建议可取消");
        }
        suggestion.setStatus(ProcurementStatus.CANCELLED);
        suggestionRepository.save(suggestion);
    }

    @Override
    @Transactional
    public ProcurementSuggestion convertToInquiry(List<Long> suggestionIds) {
        List<ProcurementSuggestion> suggestions = suggestionRepository.findByIdInAndStatus(suggestionIds, ProcurementStatus.SUGGESTED);
        if (suggestions.isEmpty()) {
            throw new BusinessException("没有可转换的采购建议");
        }

        InquiryOrder order = new InquiryOrder();
        order.setOrderNo("INQ-" + IdUtil.getSnowflakeNextIdStr());
        order.setTitle("采购询价单-" + suggestions.size() + "项");
        order.setStatus(ProcurementStatus.INQUIRY_CREATED);
        order.setNotes("由采购建议自动生成");
        inquiryOrderRepository.save(order);

        for (ProcurementSuggestion s : suggestions) {
            InquiryItem item = new InquiryItem();
            item.setOrderId(order.getId());
            item.setMaterialId(s.getMaterialId());
            item.setMaterialName(s.getMaterialName());
            item.setQuantity(s.getSuggestedQuantity());
            item.setSuggestionId(s.getId());
            inquiryItemRepository.save(item);

            s.setStatus(ProcurementStatus.INQUIRY_CREATED);
            suggestionRepository.save(s);
        }

        return suggestions.get(0);
    }
}
