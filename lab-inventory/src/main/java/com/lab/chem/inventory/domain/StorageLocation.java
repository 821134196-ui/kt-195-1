package com.lab.chem.inventory.domain;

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
@Table(name = "storage_location", uniqueConstraints = {
        @UniqueConstraint(name = "uk_storage_location_code", columnNames = "code")
})
public class StorageLocation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 64)
    private String building;

    @Column(length = 64)
    private String room;

    @Column(length = 64)
    private String cabinet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TempZone tempZone;

    @Column(precision = 12, scale = 2)
    private BigDecimal capacity;

    @Column(precision = 12, scale = 2)
    private BigDecimal currentUsage;

    @Enumerated(EnumType.STRING)
    @Column(name = "hazard_level_allowed", length = 32)
    private HazardLevel hazardLevelAllowed;
}
