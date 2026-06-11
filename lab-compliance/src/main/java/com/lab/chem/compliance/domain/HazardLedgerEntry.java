package com.lab.chem.compliance.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.HazardLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "hazard_ledger_entry")
public class HazardLedgerEntry extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "material_name", nullable = false, length = 128)
    private String materialName;

    @Column(name = "cas_number", length = 32)
    private String casNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "hazard_level", nullable = false, length = 32)
    private HazardLevel hazardLevel;

    @Column(name = "current_stock", nullable = false, precision = 12, scale = 4)
    private BigDecimal currentStock;

    @Column(name = "unit", nullable = false, length = 16)
    private String unit;

    @Column(name = "location_summary", length = 512)
    private String locationSummary;

    @Column(name = "last_verified_at")
    private LocalDate lastVerifiedAt;

    @Column(name = "last_verified_by", length = 64)
    private String lastVerifiedBy;
}
