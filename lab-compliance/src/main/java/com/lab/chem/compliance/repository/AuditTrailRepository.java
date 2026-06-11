package com.lab.chem.compliance.repository;

import com.lab.chem.compliance.domain.AuditTrail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditTrailRepository extends JpaRepository<AuditTrail, Long> {

    List<AuditTrail> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, Long entityId);

    @Query("SELECT a FROM AuditTrail a WHERE a.deleted = false " +
            "AND (:entityType IS NULL OR a.entityType = :entityType) " +
            "AND (:entityId IS NULL OR a.entityId = :entityId) " +
            "AND (:action IS NULL OR a.action = :action) " +
            "AND (:operatorId IS NULL OR a.operatorId = :operatorId) " +
            "AND (:startTime IS NULL OR a.createdAt >= :startTime) " +
            "AND (:endTime IS NULL OR a.createdAt <= :endTime)")
    Page<AuditTrail> search(@Param("entityType") String entityType,
                            @Param("entityId") Long entityId,
                            @Param("action") String action,
                            @Param("operatorId") String operatorId,
                            @Param("startTime") LocalDateTime startTime,
                            @Param("endTime") LocalDateTime endTime,
                            Pageable pageable);
}
