package com.lab.chem.procurement.repository;

import com.lab.chem.common.enums.ProcurementStatus;
import com.lab.chem.procurement.domain.ProcurementSuggestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementSuggestionRepository extends JpaRepository<ProcurementSuggestion, Long> {

    Page<ProcurementSuggestion> findByStatus(ProcurementStatus status, Pageable pageable);

    Page<ProcurementSuggestion> findByDeletedFalse(Pageable pageable);

    List<ProcurementSuggestion> findByIdInAndStatus(List<Long> ids, ProcurementStatus status);

    boolean existsByMaterialIdAndStatus(Long materialId, ProcurementStatus status);

    @Query("SELECT ps FROM ProcurementSuggestion ps WHERE ps.deleted = false AND ps.status = :status")
    List<ProcurementSuggestion> findAllActiveByStatus(@Param("status") ProcurementStatus status);
}
