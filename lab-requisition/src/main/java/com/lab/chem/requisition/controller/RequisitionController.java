package com.lab.chem.requisition.controller;

import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.domain.R;
import com.lab.chem.requisition.domain.DualPersonVerification;
import com.lab.chem.requisition.domain.RequisitionOrder;
import com.lab.chem.requisition.dto.*;
import com.lab.chem.requisition.service.ApprovalService;
import com.lab.chem.requisition.service.DualPersonLockService;
import com.lab.chem.requisition.service.RequisitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requisitions")
@RequiredArgsConstructor
public class RequisitionController {

    private final RequisitionService requisitionService;
    private final ApprovalService approvalService;
    private final DualPersonLockService dualPersonLockService;

    @PostMapping
    public R<RequisitionOrder> create(@Valid @RequestBody CreateRequisitionRequest request) {
        return R.ok(requisitionService.createRequisition(request));
    }

    @GetMapping("/{id}")
    public R<RequisitionOrder> getById(@PathVariable Long id) {
        return R.ok(requisitionService.getRequisitionById(id));
    }

    @GetMapping("/search")
    public R<PageResult<RequisitionOrder>> search(RequisitionSearchQuery query) {
        return R.ok(requisitionService.searchRequisitions(query));
    }

    @PutMapping("/{id}/cancel")
    public R<RequisitionOrder> cancel(@PathVariable Long id,
                                      @RequestParam String operatorId) {
        return R.ok(requisitionService.cancelRequisition(id, operatorId));
    }

    @PostMapping("/{id}/approve/advisor")
    public R<RequisitionOrder> approveByAdvisor(@PathVariable Long id,
                                                 @Valid @RequestBody ApprovalRequest request) {
        return R.ok(approvalService.approveByAdvisor(id, request.getApproverId(), request.getComment()));
    }

    @PostMapping("/{id}/approve/admin")
    public R<RequisitionOrder> approveByAdmin(@PathVariable Long id,
                                               @Valid @RequestBody ApprovalRequest request) {
        return R.ok(approvalService.approveByAdmin(id, request.getApproverId(), request.getComment()));
    }

    @PostMapping("/{id}/reject")
    public R<RequisitionOrder> reject(@PathVariable Long id,
                                      @Valid @RequestBody RejectRequest request) {
        return R.ok(approvalService.reject(id, request.getRejectorId(), request.getReason()));
    }

    @PostMapping("/{id}/dual-person/first-verify")
    public R<DualPersonVerification> firstPersonVerify(@PathVariable Long id,
                                                        @Valid @RequestBody DualPersonVerifyRequest request) {
        return R.ok(dualPersonLockService.firstPersonVerify(id, request.getPersonId(), request.getPersonName()));
    }

    @PostMapping("/{id}/dual-person/second-verify")
    public R<DualPersonVerification> secondPersonVerify(@PathVariable Long id,
                                                         @Valid @RequestBody DualPersonVerifyRequest request) {
        return R.ok(dualPersonLockService.secondPersonVerify(id, request.getPersonId(), request.getPersonName()));
    }

    @PostMapping("/{id}/dual-person/unlock")
    public R<DualPersonVerification> unlockForPickup(@PathVariable Long id) {
        return R.ok(dualPersonLockService.unlockForPickup(id));
    }

    @PostMapping("/{id}/dual-person/complete")
    public R<DualPersonVerification> completeDualPerson(@PathVariable Long id) {
        return R.ok(dualPersonLockService.completeDualPerson(id));
    }

    @PostMapping("/{id}/fulfill")
    public R<RequisitionOrder> fulfill(@PathVariable Long id) {
        return R.ok(requisitionService.fulfillRequisition(id));
    }
}
