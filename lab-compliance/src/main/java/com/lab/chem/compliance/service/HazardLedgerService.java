package com.lab.chem.compliance.service;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.compliance.domain.HazardLedgerEntry;

public interface HazardLedgerService {

    void syncLedger();

    PageResult<HazardLedgerEntry> getLedgerEntries(PageQuery pageQuery);

    PageResult<HazardLedgerEntry> searchLedgerEntries(String keyword, HazardLevel hazardLevel, PageQuery pageQuery);

    HazardLedgerEntry getLedgerByMaterialId(Long materialId);

    HazardLedgerEntry verifyLedgerEntry(Long entryId, String verifierId);
}
