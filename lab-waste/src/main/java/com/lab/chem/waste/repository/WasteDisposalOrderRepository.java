package com.lab.chem.waste.repository;

import com.lab.chem.common.enums.WasteStatus;
import com.lab.chem.waste.domain.WasteDisposalOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WasteDisposalOrderRepository extends JpaRepository<WasteDisposalOrder, Long> {

    Optional<WasteDisposalOrder> findByDisposalNo(String disposalNo);

    Page<WasteDisposalOrder> findByStatus(WasteStatus status, Pageable pageable);

    @Query("SELECT o FROM WasteDisposalOrder o WHERE o.deleted = false " +
            "AND (:keyword IS NULL OR o.disposalNo LIKE %:keyword% OR o.disposalCompanyName LIKE %:keyword%) " +
            "AND (:status IS NULL OR o.status = :status)")
    Page<WasteDisposalOrder> search(@Param("keyword") String keyword,
                                    @Param("status") WasteStatus status,
                                    Pageable pageable);
}
