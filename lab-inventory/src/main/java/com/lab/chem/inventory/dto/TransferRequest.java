package com.lab.chem.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {

    @NotNull(message = "批次ID不能为空")
    private Long batchId;

    @NotNull(message = "原库位ID不能为空")
    private Long fromLocationId;

    @NotNull(message = "目标库位ID不能为空")
    private Long toLocationId;

    @NotNull(message = "数量不能为空")
    private BigDecimal quantity;

    @NotBlank(message = "操作人不能为空")
    private String operatorId;

    private String reason;
}
