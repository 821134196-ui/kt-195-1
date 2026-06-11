package com.lab.chem.requisition.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RequisitionItemDTO {

    @NotNull(message = "物料ID不能为空")
    private Long materialId;

    @NotNull(message = "物料名称不能为空")
    private String materialName;

    @NotNull(message = "数量不能为空")
    @DecimalMin(value = "0.0001", message = "数量必须大于0")
    private BigDecimal quantity;

    @NotNull(message = "单位不能为空")
    private String unit;

    private Long batchId;
}
