package com.lab.chem.safety.service.impl;

import com.lab.chem.common.enums.AlertLevel;
import com.lab.chem.common.enums.AlertType;
import com.lab.chem.common.enums.TempZone;
import com.lab.chem.safety.domain.SafetyAlert;
import com.lab.chem.safety.domain.SensorData;
import com.lab.chem.safety.repository.SafetyAlertRepository;
import com.lab.chem.safety.repository.SensorDataRepository;
import com.lab.chem.safety.service.SensorMonitorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SensorMonitorServiceImpl implements SensorMonitorService {

    private final SensorDataRepository sensorDataRepository;
    private final SafetyAlertRepository alertRepository;

    @Override
    @Transactional
    public SensorData ingestSensorData(String sensorId, Long locationId, BigDecimal temperature, BigDecimal humidity) {
        SensorData data = new SensorData();
        data.setSensorId(sensorId);
        data.setLocationId(locationId);
        data.setTemperature(temperature);
        data.setHumidity(humidity);
        data.setRecordedAt(LocalDateTime.now());

        boolean isAlarm = checkIsAlarm(temperature, humidity);
        data.setAlarm(isAlarm);

        SensorData saved = sensorDataRepository.save(data);

        if (isAlarm) {
            createTemperatureOrHumidityAlert(locationId, temperature, humidity);
        }

        return saved;
    }

    @Override
    @Transactional
    public List<SafetyAlert> checkThresholds(Long locationId) {
        List<SafetyAlert> alerts = new ArrayList<>();

        SensorData latest = sensorDataRepository.findTopByLocationIdOrderByRecordedAtDesc(locationId)
                .orElse(null);
        if (latest == null) {
            return alerts;
        }

        TempZone zone = determineTempZone(latest.getTemperature());
        if (zone != null && !zone.isInRange(latest.getTemperature().doubleValue())) {
            SafetyAlert alert = new SafetyAlert();
            alert.setAlertType(AlertType.TEMP_OUT_OF_RANGE);
            alert.setAlertLevel(AlertLevel.CRITICAL);
            alert.setTitle("温度超限告警 - 位置 " + locationId);
            alert.setDescription(String.format("位置[%d]当前温度%.2f°C超出%s范围[%d°C, %d°C]",
                    locationId, latest.getTemperature(), zone.getLabel(), zone.getMinTemp(), zone.getMaxTemp()));
            alert.setRelatedEntityType("SENSOR_DATA");
            alert.setRelatedEntityId(latest.getId());
            alert.setLocationId(locationId);
            alertRepository.save(alert);
            alerts.add(alert);
        }

        BigDecimal humidityMin = new BigDecimal("30");
        BigDecimal humidityMax = new BigDecimal("70");
        if (latest.getHumidity().compareTo(humidityMin) < 0 || latest.getHumidity().compareTo(humidityMax) > 0) {
            SafetyAlert alert = new SafetyAlert();
            alert.setAlertType(AlertType.HUMIDITY_OUT_OF_RANGE);
            alert.setAlertLevel(AlertLevel.WARNING);
            alert.setTitle("湿度超限告警 - 位置 " + locationId);
            alert.setDescription(String.format("位置[%d]当前湿度%.2f%%超出范围[%.0f%%, %.0f%%]",
                    locationId, latest.getHumidity(), humidityMin, humidityMax));
            alert.setRelatedEntityType("SENSOR_DATA");
            alert.setRelatedEntityId(latest.getId());
            alert.setLocationId(locationId);
            alertRepository.save(alert);
            alerts.add(alert);
        }

        return alerts;
    }

    @Override
    public SensorData getLatestSensorData(Long locationId) {
        return sensorDataRepository.findTopByLocationIdOrderByRecordedAtDesc(locationId)
                .orElse(null);
    }

    @Override
    public List<SensorData> getSensorHistory(Long locationId, LocalDateTime from, LocalDateTime to) {
        return sensorDataRepository.findByLocationIdAndRecordedAtBetweenOrderByRecordedAtDesc(locationId, from, to);
    }

    private boolean checkIsAlarm(BigDecimal temperature, BigDecimal humidity) {
        TempZone zone = determineTempZone(temperature);
        if (zone != null && !zone.isInRange(temperature.doubleValue())) {
            return true;
        }
        BigDecimal humidityMin = new BigDecimal("30");
        BigDecimal humidityMax = new BigDecimal("70");
        return humidity.compareTo(humidityMin) < 0 || humidity.compareTo(humidityMax) > 0;
    }

    private TempZone determineTempZone(BigDecimal temperature) {
        double temp = temperature.doubleValue();
        if (temp <= -50) return TempZone.ULTRA_LOW;
        if (temp <= -5) return TempZone.FREEZE;
        if (temp <= 10) return TempZone.COOL;
        return TempZone.ROOM_TEMP;
    }

    private void createTemperatureOrHumidityAlert(Long locationId, BigDecimal temperature, BigDecimal humidity) {
        TempZone zone = determineTempZone(temperature);
        if (zone != null && !zone.isInRange(temperature.doubleValue())) {
            SafetyAlert alert = new SafetyAlert();
            alert.setAlertType(AlertType.TEMP_OUT_OF_RANGE);
            alert.setAlertLevel(AlertLevel.CRITICAL);
            alert.setTitle("温度超限告警 - 位置 " + locationId);
            alert.setDescription(String.format("位置[%d]温度%.2f°C超出%s范围[%d°C, %d°C]",
                    locationId, temperature, zone.getLabel(), zone.getMinTemp(), zone.getMaxTemp()));
            alert.setRelatedEntityType("LOCATION");
            alert.setRelatedEntityId(locationId);
            alert.setLocationId(locationId);
            alertRepository.save(alert);
        }

        BigDecimal humidityMin = new BigDecimal("30");
        BigDecimal humidityMax = new BigDecimal("70");
        if (humidity.compareTo(humidityMin) < 0 || humidity.compareTo(humidityMax) > 0) {
            SafetyAlert alert = new SafetyAlert();
            alert.setAlertType(AlertType.HUMIDITY_OUT_OF_RANGE);
            alert.setAlertLevel(AlertLevel.WARNING);
            alert.setTitle("湿度超限告警 - 位置 " + locationId);
            alert.setDescription(String.format("位置[%d]湿度%.2f%%超出范围[%.0f%%, %.0f%%]",
                    locationId, humidity, humidityMin, humidityMax));
            alert.setRelatedEntityType("LOCATION");
            alert.setRelatedEntityId(locationId);
            alert.setLocationId(locationId);
            alertRepository.save(alert);
        }
    }
}
