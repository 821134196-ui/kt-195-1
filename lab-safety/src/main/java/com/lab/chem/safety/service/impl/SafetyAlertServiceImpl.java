package com.lab.chem.safety.service.impl;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.AlertLevel;
import com.lab.chem.common.enums.AlertType;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.safety.domain.SafetyAlert;
import com.lab.chem.safety.repository.SafetyAlertRepository;
import com.lab.chem.safety.service.SafetyAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SafetyAlertServiceImpl implements SafetyAlertService {

    private final SafetyAlertRepository alertRepository;

    @Override
    @Transactional
    public SafetyAlert createAlert(AlertType alertType, AlertLevel level, String title, String description,
                                   String entityType, Long entityId, Long locationId) {
        SafetyAlert alert = new SafetyAlert();
        alert.setAlertType(alertType);
        alert.setAlertLevel(level);
        alert.setTitle(title);
        alert.setDescription(description);
        alert.setRelatedEntityType(entityType);
        alert.setRelatedEntityId(entityId);
        alert.setLocationId(locationId);
        alert.setResolved(false);
        return alertRepository.save(alert);
    }

    @Override
    public PageResult<SafetyAlert> getActiveAlerts(PageQuery pageQuery) {
        Sort sort = Sort.by(Sort.Direction.fromString(pageQuery.getSortDir()), pageQuery.getSortBy());
        PageRequest pageRequest = PageRequest.of(pageQuery.getPageNum() - 1, pageQuery.getPageSize(), sort);
        Page<SafetyAlert> page = alertRepository.findByIsResolvedFalseAndDeletedFalse(pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    @Transactional
    public SafetyAlert resolveAlert(Long alertId, String resolvedBy) {
        SafetyAlert alert = alertRepository.findById(alertId)
                .filter(a -> !a.getDeleted())
                .orElseThrow(() -> new BusinessException("安全告警不存在: " + alertId));
        if (alert.isResolved()) {
            throw new BusinessException("告警已处理");
        }
        alert.setResolved(true);
        alert.setResolvedBy(resolvedBy);
        alert.setResolvedAt(LocalDateTime.now());
        return alertRepository.save(alert);
    }

    @Override
    public List<SafetyAlert> getAlertsByLocation(Long locationId) {
        return alertRepository.findByLocationIdAndIsResolvedFalseAndDeletedFalse(locationId);
    }

    @Override
    public SafetyAlert getAlertById(Long id) {
        return alertRepository.findById(id)
                .filter(a -> !a.getDeleted())
                .orElseThrow(() -> new BusinessException("安全告警不存在: " + id));
    }
}
