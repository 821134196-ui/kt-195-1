package com.lab.chem.requisition.dto;

import com.lab.chem.common.enums.ApprovalStatus;
import lombok.Data;

@Data
public class RequisitionSearchQuery {

    private ApprovalStatus status;

    private Boolean isHazardous;

    private String applicantId;

    private String keyword;

    private Integer pageNum = 1;

    private Integer pageSize = 20;

    private String sortBy = "createdAt";

    private String sortDir = "DESC";
}
