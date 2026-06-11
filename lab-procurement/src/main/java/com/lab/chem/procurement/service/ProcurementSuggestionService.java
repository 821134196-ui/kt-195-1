package com.lab.chem.procurement.service;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.procurement.domain.ProcurementSuggestion;
import com.lab.chem.procurement.dto.MaterialStockInfo;

import java.util.List;

public interface ProcurementSuggestionService {

    List<ProcurementSuggestion> generateSuggestions(List<MaterialStockInfo> materialStockInfos);

    PageResult<ProcurementSuggestion> getSuggestions(PageQuery pageQuery);

    ProcurementSuggestion getSuggestionById(Long id);

    void cancelSuggestion(Long id);

    ProcurementSuggestion convertToInquiry(List<Long> suggestionIds);
}
