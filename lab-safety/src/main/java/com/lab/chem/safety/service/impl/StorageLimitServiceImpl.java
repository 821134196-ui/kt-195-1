package com.lab.chem.safety.service.impl;

import com.lab.chem.common.enums.AlertLevel;
import com.lab.chem.common.enums.AlertType;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.safety.domain.SafetyAlert;
import com.lab.chem.safety.domain.StorageLimitRule;
import com.lab.chem.safety.dto.LocationMaterialInfo;
import com.lab.chem.safety.repository.SafetyAlertRepository;
import com.lab.chem.safety.repository.StorageLimitRuleRepository;
import com.lab.chem.safety.service.StorageLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StorageLimitServiceImpl implements StorageLimitService {

    private final StorageLimitRuleRepository ruleRepository;
    private final SafetyAlertRepository alertRepository;

    @Override
    @Transactional
    public List<SafetyAlert> checkOverstock(Long locationId, HazardLevel hazardLevel, List<LocationMaterialInfo> materials) {
        List<SafetyAlert> alerts = new ArrayList<>();
        List<StorageLimitRule> rules = ruleRepository.findByHazardLevelAndDeletedFalse(hazardLevel);

        for (StorageLimitRule rule : rules) {
            BigDecimal totalStock = materials.stream()
                    .filter(m -> m.getHazardLevel() == hazardLevel)
                    .map(LocationMaterialInfo::getCurrentStock)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalStock.compareTo(rule.getMaxQuantity()) > 0) {
                SafetyAlert alert = new SafetyAlert();
                alert.setAlertType(AlertType.OVERSTOCK);
                alert.setAlertLevel(AlertLevel.WARNING);
                alert.setTitle("超存量告警: " + hazardLevel.name());
                alert.setDescription(String.format(
                        "位置[%d]的[%s]级别危化品库存总量%s超过限额%s%s。规则: %s",
                        locationId, hazardLevel.getLabel(), totalStock,
                        rule.getMaxQuantity(), rule.getUnit(),
                        rule.getDescription() != null ? rule.getDescription() : ""));
                alert.setRelatedEntityType("STORAGE_LIMIT_RULE");
                alert.setRelatedEntityId(rule.getId());
                alert.setLocationId(locationId);
                alertRepository.save(alert);
                alerts.add(alert);
            }
        }

        return alerts;
    }

    @Override
    @Transactional
    public StorageLimitRule createRule(StorageLimitRule rule) {
        return ruleRepository.save(rule);
    }

    @Override
    @Transactional
    public StorageLimitRule updateRule(Long id, StorageLimitRule rule) {
        StorageLimitRule existing = ruleRepository.findById(id)
                .filter(r -> !r.getDeleted())
                .orElseThrow(() -> new BusinessException("存储限量规则不存在: " + id));
        existing.setHazardLevel(rule.getHazardLevel());
        existing.setTempZone(rule.getTempZone());
        existing.setMaxQuantity(rule.getMaxQuantity());
        existing.setUnit(rule.getUnit());
        existing.setLocationType(rule.getLocationType());
        existing.setDescription(rule.getDescription());
        return ruleRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteRule(Long id) {
        StorageLimitRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("存储限量规则不存在: " + id));
        rule.setDeleted(true);
        ruleRepository.save(rule);
    }

    @Override
    public StorageLimitRule getRuleById(Long id) {
        return ruleRepository.findById(id)
                .filter(r -> !r.getDeleted())
                .orElseThrow(() -> new BusinessException("存储限量规则不存在: " + id));
    }

    @Override
    public List<StorageLimitRule> getAllRules() {
        return ruleRepository.findByDeletedFalse();
    }
}
