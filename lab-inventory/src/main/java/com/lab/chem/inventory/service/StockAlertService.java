package com.lab.chem.inventory.service;

import com.lab.chem.inventory.dto.StockAlertDTO;

import java.util.List;

public interface StockAlertService {

    List<StockAlertDTO> checkLowStock();

    List<StockAlertDTO> generateAlerts();
}
