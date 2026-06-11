package com.lab.chem.procurement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class InquiryItemRequest {

    @NotNull
    private Long materialId;

    @NotBlank
    private String materialName;

    @NotNull
    private BigDecimal quantity;

    private String unit;

    private Long suggestionId;
}
