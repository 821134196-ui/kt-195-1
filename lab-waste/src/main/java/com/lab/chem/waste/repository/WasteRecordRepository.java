package com.lab.chem.waste.repository;

import com.lab.chem.common.enums.WasteStatus;
import com.lab.chem.common.enums.WasteType;
import com.lab.chem.waste.domain.WasteRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WasteRecordRepository extends JpaRepository<WasteRecord, Long> {

    Optional<WasteRecord> findByWasteNo(String wasteNo);

    Page<WasteRecord> findByStatus(WasteStatus status, Pageable pageable);

    Page<WasteRecord> findByWasteType(WasteType wasteType, Pageable pageable);

    Page<WasteRecord> findByGeneratorId(String generatorId, Pageable pageable);

    List<WasteRecord> findByIdIn(List<Long> ids);

    @Query("SELECT wr FROM WasteRecord wr WHERE wr.deleted = false " +
            "AND (:keyword IS NULL OR wr.wasteNo LIKE %:keyword% OR wr.materialName LIKE %:keyword% OR wr.casNumber LIKE %:keyword%) " +
            "AND (:wasteType IS NULL OR wr.wasteType = :wasteType) " +
            "AND (:status IS NULL OR wr.status = :status) " +
            "AND (:hazardLevel IS NULL OR wr.hazardLevel = :hazardLevel)")
    Page<WasteRecord> search(@Param("keyword") String keyword,
                             @Param("wasteType") WasteType wasteType,
                             @Param("status") WasteStatus status,
                             @Param("hazardLevel") com.lab.chem.common.enums.HazardLevel hazardLevel,
                             Pageable pageable);
}
