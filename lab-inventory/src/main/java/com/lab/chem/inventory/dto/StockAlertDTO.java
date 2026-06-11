package com.lab.chem.inventory.dto;

import com.lab.chem.common.enums.AlertLevel;
import com.lab.chem.common.enums.AlertType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockAlertDTO {

    private Long materialId;

    private BigDecimal totalQuantity;

    private BigDecimal threshold;

    private AlertType alertType;

    private AlertLevel alertLevel;

    private String message;
}
