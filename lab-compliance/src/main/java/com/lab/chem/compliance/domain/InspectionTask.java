package com.lab.chem.compliance.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.InspectionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "inspection_task")
public class InspectionTask extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_name", nullable = false, length = 128)
    private String taskName;

    @Column(name = "description", length = 512)
    private String description;

    @Column(name = "inspector_id", nullable = false, length = 64)
    private String inspectorId;

    @Column(name = "inspector_name", nullable = false, length = 64)
    private String inspectorName;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private InspectionStatus status;

    @Column(name = "location_ids", length = 512)
    private String locationIds;

    @Column(name = "checklist", columnDefinition = "TEXT")
    private String checklist;

    @Column(name = "findings", columnDefinition = "TEXT")
    private String findings;

    @Column(name = "issues", columnDefinition = "TEXT")
    private String issues;
}
