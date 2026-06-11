package com.lab.chem.compliance.service.impl;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.compliance.domain.AuditTrail;
import com.lab.chem.compliance.repository.AuditTrailRepository;
import com.lab.chem.compliance.service.AuditTrailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditTrailServiceImpl implements AuditTrailService {

    private final AuditTrailRepository auditTrailRepository;

    @Override
    @Transactional
    public AuditTrail recordAudit(String entityType, Long entityId, String action,
                                  String operatorId, String operatorName,
                                  String beforeSnapshot, String afterSnapshot,
                                  String ip, String remarks) {
        AuditTrail trail = new AuditTrail();
        trail.setEntityType(entityType);
        trail.setEntityId(entityId);
        trail.setAction(action);
        trail.setOperatorId(operatorId);
        trail.setOperatorName(operatorName);
        trail.setBeforeSnapshot(beforeSnapshot);
        trail.setAfterSnapshot(afterSnapshot);
        trail.setIp(ip);
        trail.setRemarks(remarks);
        return auditTrailRepository.save(trail);
    }

    @Override
    public List<AuditTrail> getAuditTrail(String entityType, Long entityId) {
        return auditTrailRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId);
    }

    @Override
    public PageResult<AuditTrail> searchAuditTrails(String entityType, Long entityId, String action,
                                                     String operatorId,
                                                     LocalDateTime startTime, LocalDateTime endTime,
                                                     PageQuery pageQuery) {
        PageRequest pageRequest = buildPageRequest(pageQuery);
        Page<AuditTrail> page = auditTrailRepository.search(
                entityType, entityId, action, operatorId, startTime, endTime, pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    public void exportAuditTrail(LocalDateTime startTime, LocalDateTime endTime) {
        log.info("导出审计记录 - 占位实现，时间范围: {} ~ {}", startTime, endTime);
    }

    private PageRequest buildPageRequest(PageQuery pageQuery) {
        Sort.Direction direction = "ASC".equalsIgnoreCase(pageQuery.getSortDir())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(pageQuery.getPageNum() - 1, pageQuery.getPageSize(),
                Sort.by(direction, pageQuery.getSortBy()));
    }
}
