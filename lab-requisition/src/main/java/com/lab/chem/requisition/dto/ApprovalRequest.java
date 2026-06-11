package com.lab.chem.requisition.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApprovalRequest {

    @NotBlank(message = "审批人ID不能为空")
    private String approverId;

    private String comment;
}
