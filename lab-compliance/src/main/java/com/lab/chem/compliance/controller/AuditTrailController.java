package com.lab.chem.compliance.controller;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.domain.R;
import com.lab.chem.compliance.domain.AuditTrail;
import com.lab.chem.compliance.service.AuditTrailService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/compliance/audit")
@RequiredArgsConstructor
public class AuditTrailController {

    private final AuditTrailService auditTrailService;

    @PostMapping
    public R<AuditTrail> recordAudit(@RequestBody AuditTrailRequest request) {
        return R.ok(auditTrailService.recordAudit(
                request.entityType(), request.entityId(), request.action(),
                request.operatorId(), request.operatorName(),
                request.beforeSnapshot(), request.afterSnapshot(),
                request.ip(), request.remarks()));
    }

    @GetMapping("/{entityType}/{entityId}")
    public R<List<AuditTrail>> getAuditTrail(@PathVariable String entityType,
                                              @PathVariable Long entityId) {
        return R.ok(auditTrailService.getAuditTrail(entityType, entityId));
    }

    @GetMapping("/search")
    public R<PageResult<AuditTrail>> searchAuditTrails(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String operatorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            PageQuery pageQuery) {
        return R.ok(auditTrailService.searchAuditTrails(entityType, entityId, action,
                operatorId, startTime, endTime, pageQuery));
    }

    @GetMapping("/export")
    public R<Void> exportAuditTrail(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        auditTrailService.exportAuditTrail(startTime, endTime);
        return R.ok();
    }

    public record AuditTrailRequest(
            String entityType,
            Long entityId,
            String action,
            String operatorId,
            String operatorName,
            String beforeSnapshot,
            String afterSnapshot,
            String ip,
            String remarks
    ) {}
}
