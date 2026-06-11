package com.lab.chem.requisition.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DualPersonVerifyRequest {

    @NotBlank(message = "验证人ID不能为空")
    private String personId;

    @NotBlank(message = "验证人姓名不能为空")
    private String personName;
}
