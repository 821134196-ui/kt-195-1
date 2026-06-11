package com.lab.chem.safety.service.impl;

import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.safety.domain.IncompatibilityRule;
import com.lab.chem.safety.domain.SafetyAlert;
import com.lab.chem.safety.dto.MaterialCheckInfo;
import com.lab.chem.safety.engine.IncompatibilityRuleEngine;
import com.lab.chem.safety.repository.IncompatibilityRuleRepository;
import com.lab.chem.safety.repository.SafetyAlertRepository;
import com.lab.chem.safety.service.IncompatibilityCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IncompatibilityCheckServiceImpl implements IncompatibilityCheckService {

    private final IncompatibilityRuleEngine ruleEngine;
    private final IncompatibilityRuleRepository ruleRepository;
    private final SafetyAlertRepository alertRepository;

    @Override
    @Transactional
    public List<SafetyAlert> checkPair(MaterialCheckInfo materialA, MaterialCheckInfo materialB) {
        Long locationId = materialA.getLocationId();
        List<SafetyAlert> alerts = ruleEngine.checkIncompatibility(materialA, materialB, locationId);
        for (SafetyAlert alert : alerts) {
            alertRepository.save(alert);
        }
        return alerts;
    }

    @Override
    @Transactional
    public List<SafetyAlert> checkLocation(Long locationId, List<MaterialCheckInfo> materials) {
        List<SafetyAlert> alerts = ruleEngine.checkLocationIncompatibility(locationId, materials);
        for (SafetyAlert alert : alerts) {
            alertRepository.save(alert);
        }
        return alerts;
    }

    @Override
    @Transactional
    public IncompatibilityRule createRule(IncompatibilityRule rule) {
        return ruleRepository.save(rule);
    }

    @Override
    @Transactional
    public IncompatibilityRule updateRule(Long id, IncompatibilityRule rule) {
        IncompatibilityRule existing = ruleRepository.findById(id)
                .filter(r -> !r.getDeleted())
                .orElseThrow(() -> new BusinessException("不相容规则不存在: " + id));
        existing.setMaterialCategoryA(rule.getMaterialCategoryA());
        existing.setMaterialCategoryB(rule.getMaterialCategoryB());
        existing.setRuleType(rule.getRuleType());
        existing.setDescription(rule.getDescription());
        existing.setSeverity(rule.getSeverity());
        existing.setReference(rule.getReference());
        return ruleRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteRule(Long id) {
        IncompatibilityRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("不相容规则不存在: " + id));
        rule.setDeleted(true);
        ruleRepository.save(rule);
    }

    @Override
    public IncompatibilityRule getRuleById(Long id) {
        return ruleRepository.findById(id)
                .filter(r -> !r.getDeleted())
                .orElseThrow(() -> new BusinessException("不相容规则不存在: " + id));
    }

    @Override
    public List<IncompatibilityRule> getAllRules() {
        return ruleRepository.findByDeletedFalse();
    }
}
