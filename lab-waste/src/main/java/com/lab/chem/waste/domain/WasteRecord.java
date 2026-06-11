package com.lab.chem.waste.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.enums.WasteStatus;
import com.lab.chem.common.enums.WasteType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "waste_record", uniqueConstraints = {
        @UniqueConstraint(name = "uk_waste_no", columnNames = "waste_no")
})
public class WasteRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "waste_no", nullable = false, unique = true, length = 64)
    private String wasteNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "waste_type", nullable = false, length = 32)
    private WasteType wasteType;

    @Column(name = "description", length = 512)
    private String description;

    @Column(name = "material_id")
    private Long materialId;

    @Column(name = "material_name", length = 128)
    private String materialName;

    @Column(name = "cas_number", length = 32)
    private String casNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "hazard_level", nullable = false, length = 32)
    private HazardLevel hazardLevel;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 4)
    private BigDecimal quantity;

    @Column(name = "unit", nullable = false, length = 16)
    private String unit;

    @Column(name = "generator_id", nullable = false, length = 64)
    private String generatorId;

    @Column(name = "generator_name", nullable = false, length = 64)
    private String generatorName;

    @Column(name = "lab_room", length = 64)
    private String labRoom;

    @Column(name = "storage_location_id")
    private Long storageLocationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private WasteStatus status;

    @Column(name = "disposal_order_id")
    private Long disposalOrderId;
}
