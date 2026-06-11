package com.lab.chem.safety.repository;

import com.lab.chem.safety.domain.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    Optional<SensorData> findTopByLocationIdOrderByRecordedAtDesc(Long locationId);

    List<SensorData> findByLocationIdAndRecordedAtBetweenOrderByRecordedAtDesc(
            Long locationId, LocalDateTime from, LocalDateTime to);

    List<SensorData> findBySensorIdOrderByRecordedAtDesc(String sensorId);

    @Query("SELECT sd FROM SensorData sd WHERE sd.locationId = :locationId AND sd.isAlarm = true " +
            "ORDER BY sd.recordedAt DESC")
    List<SensorData> findAlarmDataByLocation(@Param("locationId") Long locationId);
}
