package com.lab.chem.procurement.service;

import com.lab.chem.procurement.domain.InquiryItem;
import com.lab.chem.procurement.domain.InquiryOrder;
import com.lab.chem.procurement.dto.InquiryItemRequest;
import com.lab.chem.procurement.dto.QuotationRequest;

import java.math.BigDecimal;
import java.util.List;

public interface InquiryService {

    InquiryOrder createInquiryOrder(String title, String notes, List<InquiryItemRequest> items);

    InquiryOrder getInquiryOrderById(Long id);

    InquiryItem addItemToOrder(Long orderId, InquiryItemRequest itemRequest);

    void removeItem(Long itemId);

    InquiryItem submitQuotation(Long itemId, QuotationRequest request);

    InquiryOrder confirmOrder(Long orderId);

    InquiryOrder cancelOrder(Long orderId);
}
