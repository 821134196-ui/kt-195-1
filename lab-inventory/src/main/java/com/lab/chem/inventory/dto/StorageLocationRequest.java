package com.lab.chem.inventory.dto;

import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.enums.TempZone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StorageLocationRequest {

    @NotBlank(message = "库位编码不能为空")
    private String code;

    @NotBlank(message = "库位名称不能为空")
    private String name;

    private String building;

    private String room;

    private String cabinet;

    @NotNull(message = "温区不能为空")
    private TempZone tempZone;

    private BigDecimal capacity;

    private BigDecimal currentUsage;

    private HazardLevel hazardLevelAllowed;
}
