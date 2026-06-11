package com.lab.chem.material.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.enums.MaterialCategory;
import com.lab.chem.common.enums.TempZone;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "material", uniqueConstraints = {
        @UniqueConstraint(name = "uk_cas_number", columnNames = "cas_number"),
        @UniqueConstraint(name = "uk_barcode", columnNames = "barcode")
})
public class Material extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 32)
    private MaterialCategory category;

    @Column(name = "cas_number", unique = true, length = 32)
    private String casNumber;

    @Column(name = "molecular_formula", length = 64)
    private String molecularFormula;

    @Enumerated(EnumType.STRING)
    @Column(name = "hazard_level", length = 32)
    private HazardLevel hazardLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "temp_zone", length = 32)
    private TempZone tempZone;

    @Column(name = "storage_condition", columnDefinition = "TEXT")
    private String storageCondition;

    @Column(name = "unit", length = 16)
    private String unit;

    @Column(name = "specification", length = 128)
    private String specification;

    @Column(name = "supplier_id")
    private Long supplierId;

    @Column(name = "msds_document_id")
    private Long msdsDocumentId;

    @Column(name = "low_stock_threshold")
    private Integer lowStockThreshold;

    @Column(name = "requisition_limit_per_month")
    private Integer requisitionLimitPerMonth;

    @Column(name = "requisition_frequency_per_week")
    private Integer requisitionFrequencyPerWeek;

    @Column(name = "requires_dual_person", nullable = false)
    private boolean requiresDualPerson;

    @Column(name = "barcode", unique = true, length = 64)
    private String barcode;

    @Column(name = "tags", length = 512)
    private String tags;

    @PrePersist
    @PreUpdate
    private void deriveRequiresDualPerson() {
        if (hazardLevel != null) {
            this.requiresDualPerson = hazardLevel.requiresDualPerson();
        }
    }
}
