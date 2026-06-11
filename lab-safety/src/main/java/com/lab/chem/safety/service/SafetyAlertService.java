package com.lab.chem.safety.service;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.AlertLevel;
import com.lab.chem.common.enums.AlertType;
import com.lab.chem.safety.domain.SafetyAlert;

import java.util.List;

public interface SafetyAlertService {

    SafetyAlert createAlert(AlertType alertType, AlertLevel level, String title, String description,
                            String entityType, Long entityId, Long locationId);

    PageResult<SafetyAlert> getActiveAlerts(PageQuery pageQuery);

    SafetyAlert resolveAlert(Long alertId, String resolvedBy);

    List<SafetyAlert> getAlertsByLocation(Long locationId);

    SafetyAlert getAlertById(Long id);
}
