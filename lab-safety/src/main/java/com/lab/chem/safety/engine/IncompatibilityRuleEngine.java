package com.lab.chem.safety.engine;

import com.lab.chem.common.enums.AlertLevel;
import com.lab.chem.common.enums.AlertType;
import com.lab.chem.safety.domain.IncompatibilityRule;
import com.lab.chem.safety.domain.SafetyAlert;
import com.lab.chem.safety.dto.MaterialCheckInfo;
import com.lab.chem.safety.repository.IncompatibilityRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class IncompatibilityRuleEngine {

    private final IncompatibilityRuleRepository ruleRepository;

    public List<SafetyAlert> checkIncompatibility(MaterialCheckInfo materialA, MaterialCheckInfo materialB, Long locationId) {
        List<SafetyAlert> alerts = new ArrayList<>();

        List<String> categoriesA = getCategories(materialA);
        List<String> categoriesB = getCategories(materialB);

        Set<String> matchedRuleIds = new HashSet<>();

        for (String catA : categoriesA) {
            for (String catB : categoriesB) {
                if (catA.equals(catB)) {
                    continue;
                }
                List<IncompatibilityRule> rules = ruleRepository.findRulesBetween(catA, catB);
                for (IncompatibilityRule rule : rules) {
                    if (matchedRuleIds.contains(rule.getId().toString())) {
                        continue;
                    }
                    matchedRuleIds.add(rule.getId().toString());

                    SafetyAlert alert = new SafetyAlert();
                    alert.setAlertType(AlertType.INCOMPATIBLE_STORAGE);
                    alert.setAlertLevel(rule.getSeverity());
                    alert.setTitle("不相容存储冲突: " + materialA.getMaterialName() + " 与 " + materialB.getMaterialName());
                    alert.setDescription(String.format(
                            "物料[%s](类别:%s)与物料[%s](类别:%s)存在不相容规则[%s]: %s。法规依据: %s",
                            materialA.getMaterialName(), catA,
                            materialB.getMaterialName(), catB,
                            rule.getRuleType(), rule.getDescription(),
                            rule.getReference() != null ? rule.getReference() : "无"));
                    alert.setRelatedEntityType("INCOMPATIBILITY_RULE");
                    alert.setRelatedEntityId(rule.getId());
                    alert.setLocationId(locationId);
                    alert.setResolved(false);
                    alerts.add(alert);
                }
            }
        }

        return alerts;
    }

    public List<SafetyAlert> checkLocationIncompatibility(Long locationId, List<MaterialCheckInfo> materials) {
        List<SafetyAlert> alerts = new ArrayList<>();

        for (int i = 0; i < materials.size(); i++) {
            for (int j = i + 1; j < materials.size(); j++) {
                List<SafetyAlert> pairAlerts = checkIncompatibility(materials.get(i), materials.get(j), locationId);
                alerts.addAll(pairAlerts);
            }
        }

        return alerts;
    }

    private List<String> getCategories(MaterialCheckInfo info) {
        List<String> categories = new ArrayList<>();
        if (info.getCasNumber() != null && !info.getCasNumber().isBlank()) {
            categories.add("CAS:" + info.getCasNumber());
        }
        if (info.getHazardCategories() != null) {
            categories.addAll(info.getHazardCategories());
        }
        return categories;
    }
}
