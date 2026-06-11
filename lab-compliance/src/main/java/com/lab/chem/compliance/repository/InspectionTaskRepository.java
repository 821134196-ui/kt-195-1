package com.lab.chem.compliance.repository;

import com.lab.chem.common.enums.InspectionStatus;
import com.lab.chem.compliance.domain.InspectionTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InspectionTaskRepository extends JpaRepository<InspectionTask, Long> {

    Page<InspectionTask> findByStatus(InspectionStatus status, Pageable pageable);

    Page<InspectionTask> findByInspectorId(String inspectorId, Pageable pageable);

    List<InspectionTask> findByStatusAndScheduledDateBefore(InspectionStatus status, LocalDate date);

    @Query("SELECT t FROM InspectionTask t WHERE t.deleted = false " +
            "AND (:keyword IS NULL OR t.taskName LIKE %:keyword%) " +
            "AND (:status IS NULL OR t.status = :status) " +
            "AND (:inspectorId IS NULL OR t.inspectorId = :inspectorId)")
    Page<InspectionTask> search(@Param("keyword") String keyword,
                                @Param("status") InspectionStatus status,
                                @Param("inspectorId") String inspectorId,
                                Pageable pageable);

    @Modifying
    @Query("UPDATE InspectionTask t SET t.status = com.lab.chem.common.enums.InspectionStatus.OVERDUE " +
            "WHERE t.status = com.lab.chem.common.enums.InspectionStatus.PENDING " +
            "AND t.scheduledDate < :today")
    int markOverdue(@Param("today") LocalDate today);
}
