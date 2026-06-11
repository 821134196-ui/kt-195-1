package com.lab.chem.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OutboundRequest {

    @NotNull(message = "批次ID不能为空")
    private Long batchId;

    @NotNull(message = "数量不能为空")
    private BigDecimal quantity;

    @NotBlank(message = "操作人不能为空")
    private String operatorId;

    private String reason;

    private Long requisitionOrderId;
}
