package com.lab.chem.safety.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sensor_data")
public class SensorData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sensor_id", nullable = false, length = 40)
    private String sensorId;

    @Column(name = "location_id", nullable = false)
    private Long locationId;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal temperature;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal humidity;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @Column(name = "is_alarm", nullable = false)
    private boolean isAlarm;
}
