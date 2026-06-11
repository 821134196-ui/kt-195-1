package com.lab.chem.procurement.repository;

import com.lab.chem.procurement.domain.InquiryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InquiryItemRepository extends JpaRepository<InquiryItem, Long> {

    List<InquiryItem> findByOrderId(Long orderId);

    List<InquiryItem> findBySuggestionId(Long suggestionId);
}
