package com.lab.chem.requisition.domain;

import com.lab.chem.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "requisition_limit")
public class RequisitionLimit extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(name = "monthly_limit", nullable = false)
    private Integer monthlyLimit;

    @Column(name = "monthly_used", nullable = false)
    private Integer monthlyUsed = 0;

    @Column(name = "weekly_limit", nullable = false)
    private Integer weeklyLimit;

    @Column(name = "weekly_used", nullable = false)
    private Integer weeklyUsed = 0;

    @Column(name = "period_month", nullable = false, length = 8)
    private String periodMonth;

    @Column(name = "period_week", nullable = false, length = 8)
    private String periodWeek;
}
