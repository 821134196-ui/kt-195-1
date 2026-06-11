package com.lab.chem.safety.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.enums.TempZone;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "storage_limit_rule")
public class StorageLimitRule extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "hazard_level", nullable = false, length = 30)
    private HazardLevel hazardLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "temp_zone", nullable = false, length = 30)
    private TempZone tempZone;

    @Column(name = "max_quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal maxQuantity;

    @Column(length = 20)
    private String unit;

    @Column(name = "location_type", length = 50)
    private String locationType;

    @Column(length = 500)
    private String description;
}
