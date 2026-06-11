package com.lab.chem.compliance.controller;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.domain.R;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.compliance.domain.HazardLedgerEntry;
import com.lab.chem.compliance.service.HazardLedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/compliance/ledger")
@RequiredArgsConstructor
public class HazardLedgerController {

    private final HazardLedgerService hazardLedgerService;

    @PostMapping("/sync")
    public R<Void> syncLedger() {
        hazardLedgerService.syncLedger();
        return R.ok();
    }

    @GetMapping
    public R<PageResult<HazardLedgerEntry>> getLedgerEntries(PageQuery pageQuery) {
        return R.ok(hazardLedgerService.getLedgerEntries(pageQuery));
    }

    @GetMapping("/search")
    public R<PageResult<HazardLedgerEntry>> searchLedgerEntries(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) HazardLevel hazardLevel,
            PageQuery pageQuery) {
        return R.ok(hazardLedgerService.searchLedgerEntries(keyword, hazardLevel, pageQuery));
    }

    @GetMapping("/material/{materialId}")
    public R<HazardLedgerEntry> getLedgerByMaterialId(@PathVariable Long materialId) {
        return R.ok(hazardLedgerService.getLedgerByMaterialId(materialId));
    }

    @PutMapping("/{entryId}/verify")
    public R<HazardLedgerEntry> verifyLedgerEntry(@PathVariable Long entryId,
                                                   @RequestParam String verifierId) {
        return R.ok(hazardLedgerService.verifyLedgerEntry(entryId, verifierId));
    }
}
