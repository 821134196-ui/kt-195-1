package com.lab.chem.safety.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MaterialCheckInfo {

    @NotNull
    private Long materialId;

    @NotBlank
    private String materialName;

    private String casNumber;

    private List<String> hazardCategories;

    private Long locationId;
}
