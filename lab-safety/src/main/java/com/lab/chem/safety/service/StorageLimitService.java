package com.lab.chem.safety.service;

import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.safety.domain.StorageLimitRule;
import com.lab.chem.safety.domain.SafetyAlert;
import com.lab.chem.safety.dto.LocationMaterialInfo;

import java.math.BigDecimal;
import java.util.List;

public interface StorageLimitService {

    List<SafetyAlert> checkOverstock(Long locationId, HazardLevel hazardLevel, List<LocationMaterialInfo> materials);

    StorageLimitRule createRule(StorageLimitRule rule);

    StorageLimitRule updateRule(Long id, StorageLimitRule rule);

    void deleteRule(Long id);

    StorageLimitRule getRuleById(Long id);

    List<StorageLimitRule> getAllRules();
}
