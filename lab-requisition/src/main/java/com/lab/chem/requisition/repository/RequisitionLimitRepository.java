package com.lab.chem.requisition.repository;

import com.lab.chem.requisition.domain.RequisitionLimit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RequisitionLimitRepository extends JpaRepository<RequisitionLimit, Long> {

    Optional<RequisitionLimit> findByMaterialIdAndUserId(Long materialId, String userId);

    List<RequisitionLimit> findByUserIdAndPeriodMonth(String userId, String periodMonth);

    List<RequisitionLimit> findByUserIdAndPeriodWeek(String userId, String periodWeek);
}
