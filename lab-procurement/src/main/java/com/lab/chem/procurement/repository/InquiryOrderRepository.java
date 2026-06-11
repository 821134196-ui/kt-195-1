package com.lab.chem.procurement.repository;

import com.lab.chem.common.enums.ProcurementStatus;
import com.lab.chem.procurement.domain.InquiryOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InquiryOrderRepository extends JpaRepository<InquiryOrder, Long> {

    Page<InquiryOrder> findByDeletedFalse(Pageable pageable);

    Page<InquiryOrder> findByStatus(ProcurementStatus status, Pageable pageable);

    boolean existsByOrderNo(String orderNo);
}
