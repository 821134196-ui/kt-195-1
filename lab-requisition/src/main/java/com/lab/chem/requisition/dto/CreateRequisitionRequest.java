package com.lab.chem.requisition.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateRequisitionRequest {

    @NotBlank(message = "申请人ID不能为空")
    private String applicantId;

    @NotBlank(message = "申请人姓名不能为空")
    private String applicantName;

    @NotEmpty(message = "领用明细不能为空")
    @Valid
    private List<RequisitionItemDTO> items;
}
