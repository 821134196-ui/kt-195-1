package com.lab.chem.safety.controller;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.domain.R;
import com.lab.chem.common.enums.AlertLevel;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.safety.domain.IncompatibilityRule;
import com.lab.chem.safety.domain.SafetyAlert;
import com.lab.chem.safety.domain.SensorData;
import com.lab.chem.safety.domain.StorageLimitRule;
import com.lab.chem.safety.dto.LocationMaterialInfo;
import com.lab.chem.safety.dto.MaterialCheckInfo;
import com.lab.chem.safety.service.IncompatibilityCheckService;
import com.lab.chem.safety.service.SafetyAlertService;
import com.lab.chem.safety.service.SensorMonitorService;
import com.lab.chem.safety.service.StorageLimitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/safety")
@RequiredArgsConstructor
public class SafetyAlertController {

    private final SafetyAlertService alertService;
    private final IncompatibilityCheckService incompatibilityCheckService;
    private final StorageLimitService storageLimitService;
    private final SensorMonitorService sensorMonitorService;

    @GetMapping("/alerts")
    public R<PageResult<SafetyAlert>> getActiveAlerts(PageQuery pageQuery) {
        return R.ok(alertService.getActiveAlerts(pageQuery));
    }

    @GetMapping("/alerts/{id}")
    public R<SafetyAlert> getAlert(@PathVariable Long id) {
        return R.ok(alertService.getAlertById(id));
    }

    @PutMapping("/alerts/{id}/resolve")
    public R<SafetyAlert> resolveAlert(@PathVariable Long id, @RequestParam String resolvedBy) {
        return R.ok(alertService.resolveAlert(id, resolvedBy));
    }

    @PostMapping("/incompatibility/check-pair")
    public R<List<SafetyAlert>> checkPair(@Valid @RequestBody List<MaterialCheckInfo> materials) {
        if (materials.size() != 2) {
            return R.fail("需要恰好2个物料进行配对检查");
        }
        return R.ok(incompatibilityCheckService.checkPair(materials.get(0), materials.get(1)));
    }

    @PostMapping("/incompatibility/check-location")
    public R<List<SafetyAlert>> checkLocation(@RequestParam Long locationId,
                                               @Valid @RequestBody List<MaterialCheckInfo> materials) {
        return R.ok(incompatibilityCheckService.checkLocation(locationId, materials));
    }

    @GetMapping("/incompatibility-rules")
    public R<List<IncompatibilityRule>> getAllRules() {
        return R.ok(incompatibilityCheckService.getAllRules());
    }

    @GetMapping("/incompatibility-rules/{id}")
    public R<IncompatibilityRule> getRule(@PathVariable Long id) {
        return R.ok(incompatibilityCheckService.getRuleById(id));
    }

    @PostMapping("/incompatibility-rules")
    public R<IncompatibilityRule> createRule(@Valid @RequestBody IncompatibilityRule rule) {
        return R.ok(incompatibilityCheckService.createRule(rule));
    }

    @PutMapping("/incompatibility-rules/{id}")
    public R<IncompatibilityRule> updateRule(@PathVariable Long id, @Valid @RequestBody IncompatibilityRule rule) {
        return R.ok(incompatibilityCheckService.updateRule(id, rule));
    }

    @DeleteMapping("/incompatibility-rules/{id}")
    public R<Void> deleteRule(@PathVariable Long id) {
        incompatibilityCheckService.deleteRule(id);
        return R.ok();
    }

    @GetMapping("/storage-limit-rules")
    public R<List<StorageLimitRule>> getStorageLimitRules() {
        return R.ok(storageLimitService.getAllRules());
    }

    @GetMapping("/storage-limit-rules/{id}")
    public R<StorageLimitRule> getStorageLimitRule(@PathVariable Long id) {
        return R.ok(storageLimitService.getRuleById(id));
    }

    @PostMapping("/storage-limit-rules")
    public R<StorageLimitRule> createStorageLimitRule(@Valid @RequestBody StorageLimitRule rule) {
        return R.ok(storageLimitService.createRule(rule));
    }

    @PutMapping("/storage-limit-rules/{id}")
    public R<StorageLimitRule> updateStorageLimitRule(@PathVariable Long id, @Valid @RequestBody StorageLimitRule rule) {
        return R.ok(storageLimitService.updateRule(id, rule));
    }

    @DeleteMapping("/storage-limit-rules/{id}")
    public R<Void> deleteStorageLimitRule(@PathVariable Long id) {
        storageLimitService.deleteRule(id);
        return R.ok();
    }

    @PostMapping("/sensor-data")
    public R<SensorData> ingestSensorData(@RequestParam String sensorId,
                                           @RequestParam Long locationId,
                                           @RequestParam BigDecimal temperature,
                                           @RequestParam BigDecimal humidity) {
        return R.ok(sensorMonitorService.ingestSensorData(sensorId, locationId, temperature, humidity));
    }

    @GetMapping("/sensor-data/{locationId}/latest")
    public R<SensorData> getLatestSensorData(@PathVariable Long locationId) {
        return R.ok(sensorMonitorService.getLatestSensorData(locationId));
    }

    @GetMapping("/sensor-data/{locationId}/history")
    public R<List<SensorData>> getSensorHistory(@PathVariable Long locationId,
                                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return R.ok(sensorMonitorService.getSensorHistory(locationId, from, to));
    }
}
