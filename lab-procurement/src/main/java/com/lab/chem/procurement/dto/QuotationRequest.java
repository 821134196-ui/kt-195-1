package com.lab.chem.procurement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class QuotationRequest {

    @NotNull
    private BigDecimal quotedPrice;

    @NotBlank
    private String quotedBy;
}
