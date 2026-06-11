package com.lab.chem.inventory.dto;

import com.lab.chem.common.enums.BatchStatus;
import lombok.Data;

@Data
public class BatchSearchRequest {

    private String keyword;

    private BatchStatus status;

    private Long materialId;
}
