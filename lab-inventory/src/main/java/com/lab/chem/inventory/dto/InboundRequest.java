package com.lab.chem.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class InboundRequest {

    @NotNull(message = "物料ID不能为空")
    private Long materialId;

    @NotBlank(message = "批次号不能为空")
    private String batchNo;

    @NotNull(message = "数量不能为空")
    private BigDecimal quantity;

    @NotBlank(message = "单位不能为空")
    private String unit;

    private LocalDate manufactureDate;

    private LocalDate expiryDate;

    private Long storageLocationId;

    private Long supplierId;

    private BigDecimal purchasePrice;

    private String notes;
}
