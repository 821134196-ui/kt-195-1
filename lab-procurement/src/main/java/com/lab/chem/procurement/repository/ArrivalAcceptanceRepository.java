package com.lab.chem.procurement.repository;

import com.lab.chem.procurement.domain.ArrivalAcceptance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArrivalAcceptanceRepository extends JpaRepository<ArrivalAcceptance, Long> {

    List<ArrivalAcceptance> findByInquiryOrderId(Long inquiryOrderId);

    @Query("SELECT aa FROM ArrivalAcceptance aa WHERE aa.inquiryOrderId = :orderId AND aa.isQualified = true AND aa.deleted = false")
    List<ArrivalAcceptance> findQualifiedByOrderId(@Param("orderId") Long orderId);
}
