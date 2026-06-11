package com.lab.chem.procurement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MaterialStockInfo {

    @NotNull
    private Long materialId;

    @NotBlank
    private String materialName;

    private String casNumber;

    @NotNull
    private BigDecimal currentStock;

    @NotNull
    private BigDecimal safetyStock;

    private int priority = 3;
}
