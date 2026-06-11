package com.lab.chem.requisition.domain;

import com.lab.chem.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "requisition_item")
public class RequisitionItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "material_name", nullable = false, length = 128)
    private String materialName;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 4)
    private BigDecimal quantity;

    @Column(name = "unit", nullable = false, length = 16)
    private String unit;

    @Column(name = "batch_id")
    private Long batchId;

    @Column(name = "fulfilled_quantity", precision = 12, scale = 4)
    private BigDecimal fulfilledQuantity;
}
