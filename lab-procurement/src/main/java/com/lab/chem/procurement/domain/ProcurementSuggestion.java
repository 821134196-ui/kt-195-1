package com.lab.chem.procurement.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.ProcurementStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "procurement_suggestion")
public class ProcurementSuggestion extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "material_name", nullable = false)
    private String materialName;

    @Column(name = "cas_number", length = 20)
    private String casNumber;

    @Column(name = "current_stock", nullable = false, precision = 12, scale = 2)
    private BigDecimal currentStock;

    @Column(name = "safety_stock", nullable = false, precision = 12, scale = 2)
    private BigDecimal safetyStock;

    @Column(name = "suggested_quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal suggestedQuantity;

    @Column(length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProcurementStatus status;

    @Column(nullable = false)
    private int priority;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;
}
