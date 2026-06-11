package com.lab.chem.inventory.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.BatchStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "inventory_batch", uniqueConstraints = {
        @UniqueConstraint(name = "uk_batch_no", columnNames = "batchNo"),
        @UniqueConstraint(name = "uk_batch_barcode", columnNames = "barcode")
})
public class InventoryBatch extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long materialId;

    @Column(nullable = false, unique = true, length = 64)
    private String batchNo;

    @Column(nullable = false, unique = true, length = 128)
    private String barcode;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal quantity;

    @Column(nullable = false, length = 32)
    private String unit;

    @Column(name = "manufacture_date")
    private LocalDate manufactureDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BatchStatus status;

    @Column(name = "storage_location_id")
    private Long storageLocationId;

    @Column(name = "supplier_id")
    private Long supplierId;

    @Column(name = "purchase_price", precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    @Column(length = 512)
    private String notes;
}
