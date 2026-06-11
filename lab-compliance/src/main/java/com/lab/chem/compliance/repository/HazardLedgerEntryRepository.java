package com.lab.chem.compliance.repository;

import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.compliance.domain.HazardLedgerEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HazardLedgerEntryRepository extends JpaRepository<HazardLedgerEntry, Long> {

    Optional<HazardLedgerEntry> findByMaterialId(Long materialId);

    @Query("SELECT h FROM HazardLedgerEntry h WHERE h.deleted = false " +
            "AND (:keyword IS NULL OR h.materialName LIKE %:keyword% OR h.casNumber LIKE %:keyword%) " +
            "AND (:hazardLevel IS NULL OR h.hazardLevel = :hazardLevel)")
    Page<HazardLedgerEntry> search(@Param("keyword") String keyword,
                                   @Param("hazardLevel") HazardLevel hazardLevel,
                                   Pageable pageable);
}
