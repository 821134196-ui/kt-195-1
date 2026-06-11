package com.lab.chem.requisition.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.ApprovalStatus;
import com.lab.chem.common.enums.DualPersonState;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "requisition_order")
public class RequisitionOrder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_no", nullable = false, unique = true, length = 64)
    private String orderNo;

    @Column(name = "applicant_id", nullable = false, length = 64)
    private String applicantId;

    @Column(name = "applicant_name", nullable = false, length = 64)
    private String applicantName;

    @Column(name = "advisor_id", length = 64)
    private String advisorId;

    @Column(name = "admin_id", length = 64)
    private String adminId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ApprovalStatus status;

    @Column(name = "is_hazardous", nullable = false)
    private boolean isHazardous;

    @Column(name = "requires_dual_person", nullable = false)
    private boolean requiresDualPerson;

    @Enumerated(EnumType.STRING)
    @Column(name = "dual_person_state", length = 32)
    private DualPersonState dualPersonState;

    @Column(name = "approval_comment", length = 512)
    private String approvalComment;

    @Column(name = "reject_reason", length = 512)
    private String rejectReason;
}
