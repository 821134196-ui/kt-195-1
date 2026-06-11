package com.lab.chem.compliance.service;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.compliance.domain.AuditTrail;

import java.time.LocalDateTime;

public interface AuditTrailService {

    AuditTrail recordAudit(String entityType, Long entityId, String action,
                           String operatorId, String operatorName,
                           String beforeSnapshot, String afterSnapshot,
                           String ip, String remarks);

    java.util.List<AuditTrail> getAuditTrail(String entityType, Long entityId);

    PageResult<AuditTrail> searchAuditTrails(String entityType, Long entityId, String action,
                                             String operatorId,
                                             LocalDateTime startTime, LocalDateTime endTime,
                                             PageQuery pageQuery);

    void exportAuditTrail(LocalDateTime startTime, LocalDateTime endTime);
}
