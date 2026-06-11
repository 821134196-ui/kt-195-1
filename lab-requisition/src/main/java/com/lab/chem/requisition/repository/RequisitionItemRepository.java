package com.lab.chem.requisition.repository;

import com.lab.chem.requisition.domain.RequisitionItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequisitionItemRepository extends JpaRepository<RequisitionItem, Long> {

    List<RequisitionItem> findByOrderId(Long orderId);

    List<RequisitionItem> findByMaterialId(Long materialId);
}
