package com.lab.chem.safety.service;

import com.lab.chem.safety.domain.SafetyAlert;
import com.lab.chem.safety.domain.SensorData;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface SensorMonitorService {

    SensorData ingestSensorData(String sensorId, Long locationId, BigDecimal temperature, BigDecimal humidity);

    List<SafetyAlert> checkThresholds(Long locationId);

    SensorData getLatestSensorData(Long locationId);

    List<SensorData> getSensorHistory(Long locationId, LocalDateTime from, LocalDateTime to);
}
