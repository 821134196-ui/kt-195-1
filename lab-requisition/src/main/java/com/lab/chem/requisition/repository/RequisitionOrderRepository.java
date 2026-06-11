package com.lab.chem.requisition.repository;

import com.lab.chem.common.enums.ApprovalStatus;
import com.lab.chem.requisition.domain.RequisitionOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RequisitionOrderRepository extends JpaRepository<RequisitionOrder, Long> {

    List<RequisitionOrder> findByApplicantId(String applicantId);

    Page<RequisitionOrder> findByApplicantId(String applicantId, Pageable pageable);

    Page<RequisitionOrder> findByStatus(ApprovalStatus status, Pageable pageable);

    Page<RequisitionOrder> findByIsHazardous(boolean isHazardous, Pageable pageable);

    @Query("SELECT o FROM RequisitionOrder o WHERE " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:isHazardous IS NULL OR o.isHazardous = :isHazardous) AND " +
           "(:applicantId IS NULL OR o.applicantId = :applicantId) AND " +
           "(:keyword IS NULL OR o.orderNo LIKE %:keyword% OR o.applicantName LIKE %:keyword%)")
    Page<RequisitionOrder> search(@Param("status") ApprovalStatus status,
                                  @Param("isHazardous") Boolean isHazardous,
                                  @Param("applicantId") String applicantId,
                                  @Param("keyword") String keyword,
                                  Pageable pageable);
}
