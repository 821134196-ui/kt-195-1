package com.lab.chem.safety.dto;

import com.lab.chem.common.enums.HazardLevel;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LocationMaterialInfo {

    @NotNull
    private Long materialId;

    private String materialName;

    private String casNumber;

    private HazardLevel hazardLevel;

    private BigDecimal currentStock;

    private String unit;
}
