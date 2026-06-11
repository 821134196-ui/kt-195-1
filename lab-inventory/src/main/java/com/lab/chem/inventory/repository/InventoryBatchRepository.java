package com.lab.chem.inventory.repository;

import com.lab.chem.common.enums.BatchStatus;
import com.lab.chem.inventory.domain.InventoryBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, Long> {

    List<InventoryBatch> findByMaterialId(Long materialId);

    List<InventoryBatch> findByStatus(BatchStatus status);

    List<InventoryBatch> findByExpiryDateBefore(LocalDate date);

    List<InventoryBatch> findByExpiryDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT b FROM InventoryBatch b WHERE b.deleted = false AND " +
            "(:keyword IS NULL OR b.batchNo LIKE %:keyword% OR b.barcode LIKE %:keyword%) AND " +
            "(:status IS NULL OR b.status = :status) AND " +
            "(:materialId IS NULL OR b.materialId = :materialId)")
    Page<InventoryBatch> search(@Param("keyword") String keyword,
                                @Param("status") BatchStatus status,
                                @Param("materialId") Long materialId,
                                Pageable pageable);

    @Query("SELECT SUM(b.quantity) FROM InventoryBatch b WHERE b.deleted = false AND b.materialId = :materialId AND b.status IN :statuses")
    java.math.BigDecimal sumQuantityByMaterialIdAndStatusIn(@Param("materialId") Long materialId,
                                                             @Param("statuses") List<BatchStatus> statuses);
}
