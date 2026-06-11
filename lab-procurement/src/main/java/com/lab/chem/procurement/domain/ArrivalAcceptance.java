package com.lab.chem.procurement.domain;

import com.lab.chem.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "arrival_acceptance")
public class ArrivalAcceptance extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "inquiry_order_id", nullable = false)
    private Long inquiryOrderId;

    @Column(name = "inquiry_item_id", nullable = false)
    private Long inquiryItemId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "batch_no", nullable = false, length = 40)
    private String batchNo;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    @Column(length = 20)
    private String unit;

    @Column(name = "arrived_at", nullable = false)
    private LocalDateTime arrivedAt;

    @Column(name = "accepted_by", nullable = false, length = 64)
    private String acceptedBy;

    @Column(name = "inspection_result", length = 200)
    private String inspectionResult;

    @Column(name = "is_qualified", nullable = false)
    private boolean isQualified;

    @Column(length = 500)
    private String notes;
}
