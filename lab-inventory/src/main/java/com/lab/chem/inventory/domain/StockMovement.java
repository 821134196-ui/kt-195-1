package com.lab.chem.inventory.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.MovementType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "stock_movement", uniqueConstraints = {
        @UniqueConstraint(name = "uk_movement_no", columnNames = "movementNo")
})
public class StockMovement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 128)
    private String movementNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MovementType movementType;

    @Column(nullable = false)
    private Long materialId;

    @Column
    private Long batchId;

    @Column(name = "from_location_id")
    private Long fromLocationId;

    @Column(name = "to_location_id")
    private Long toLocationId;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal quantity;

    @Column(nullable = false, length = 64)
    private String operatorId;

    @Column(length = 512)
    private String reason;

    @Column(name = "requisition_order_id")
    private Long requisitionOrderId;
}
