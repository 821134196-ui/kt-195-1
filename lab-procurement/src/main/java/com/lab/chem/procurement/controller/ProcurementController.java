package com.lab.chem.procurement.controller;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.domain.R;
import com.lab.chem.procurement.domain.ArrivalAcceptance;
import com.lab.chem.procurement.domain.InquiryItem;
import com.lab.chem.procurement.domain.InquiryOrder;
import com.lab.chem.procurement.domain.ProcurementSuggestion;
import com.lab.chem.procurement.dto.ArrivalRegistrationRequest;
import com.lab.chem.procurement.dto.InquiryItemRequest;
import com.lab.chem.procurement.dto.MaterialStockInfo;
import com.lab.chem.procurement.dto.QuotationRequest;
import com.lab.chem.procurement.service.ArrivalAcceptanceService;
import com.lab.chem.procurement.service.InquiryService;
import com.lab.chem.procurement.service.ProcurementSuggestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/procurement")
@RequiredArgsConstructor
public class ProcurementController {

    private final ProcurementSuggestionService suggestionService;
    private final InquiryService inquiryService;
    private final ArrivalAcceptanceService arrivalService;

    @GetMapping("/suggestions")
    public R<PageResult<ProcurementSuggestion>> getSuggestions(PageQuery pageQuery) {
        return R.ok(suggestionService.getSuggestions(pageQuery));
    }

    @PostMapping("/suggestions/generate")
    public R<List<ProcurementSuggestion>> generateSuggestions(@Valid @RequestBody List<MaterialStockInfo> stockInfos) {
        return R.ok(suggestionService.generateSuggestions(stockInfos));
    }

    @PutMapping("/suggestions/{id}/cancel")
    public R<Void> cancelSuggestion(@PathVariable Long id) {
        suggestionService.cancelSuggestion(id);
        return R.ok();
    }

    @PostMapping("/inquiries")
    public R<ProcurementSuggestion> convertToInquiry(@RequestBody List<Long> suggestionIds) {
        return R.ok(suggestionService.convertToInquiry(suggestionIds));
    }

    @GetMapping("/inquiries/{id}")
    public R<InquiryOrder> getInquiryOrder(@PathVariable Long id) {
        return R.ok(inquiryService.getInquiryOrderById(id));
    }

    @PostMapping("/inquiries/{id}/items")
    public R<InquiryItem> addItemToOrder(@PathVariable Long id, @Valid @RequestBody InquiryItemRequest request) {
        return R.ok(inquiryService.addItemToOrder(id, request));
    }

    @PutMapping("/inquiries/items/{itemId}/quote")
    public R<InquiryItem> submitQuotation(@PathVariable Long itemId, @Valid @RequestBody QuotationRequest request) {
        return R.ok(inquiryService.submitQuotation(itemId, request));
    }

    @PutMapping("/inquiries/{id}/confirm")
    public R<InquiryOrder> confirmOrder(@PathVariable Long id) {
        return R.ok(inquiryService.confirmOrder(id));
    }

    @PostMapping("/arrivals")
    public R<List<ArrivalAcceptance>> registerArrival(@Valid @RequestBody ArrivalRegistrationRequest request) {
        return R.ok(arrivalService.registerArrival(request));
    }

    @PutMapping("/arrivals/{id}/accept")
    public R<ArrivalAcceptance> inspectAndAccept(@PathVariable Long id,
                                                  @RequestParam String inspectionResult,
                                                  @RequestParam boolean isQualified) {
        return R.ok(arrivalService.inspectAndAccept(id, inspectionResult, isQualified));
    }

    @PutMapping("/arrivals/{id}/reject")
    public R<ArrivalAcceptance> rejectArrival(@PathVariable Long id, @RequestParam String reason) {
        return R.ok(arrivalService.rejectArrival(id, reason));
    }
}
