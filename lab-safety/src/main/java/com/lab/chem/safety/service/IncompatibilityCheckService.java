package com.lab.chem.safety.service;

import com.lab.chem.safety.domain.IncompatibilityRule;
import com.lab.chem.safety.domain.SafetyAlert;
import com.lab.chem.safety.dto.MaterialCheckInfo;

import java.util.List;

public interface IncompatibilityCheckService {

    List<SafetyAlert> checkPair(MaterialCheckInfo materialA, MaterialCheckInfo materialB);

    List<SafetyAlert> checkLocation(Long locationId, List<MaterialCheckInfo> materials);

    IncompatibilityRule createRule(IncompatibilityRule rule);

    IncompatibilityRule updateRule(Long id, IncompatibilityRule rule);

    void deleteRule(Long id);

    IncompatibilityRule getRuleById(Long id);

    List<IncompatibilityRule> getAllRules();
}
