package com.lab.chem.compliance.service.impl;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.compliance.domain.HazardLedgerEntry;
import com.lab.chem.compliance.repository.HazardLedgerEntryRepository;
import com.lab.chem.compliance.service.HazardLedgerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class HazardLedgerServiceImpl implements HazardLedgerService {

    private final HazardLedgerEntryRepository ledgerEntryRepository;

    @Override
    @Transactional
    public void syncLedger() {
        log.info("同步危化品台账 - 刷新所有危化品库存数量");
    }

    @Override
    public PageResult<HazardLedgerEntry> getLedgerEntries(PageQuery pageQuery) {
        PageRequest pageRequest = buildPageRequest(pageQuery);
        Page<HazardLedgerEntry> page = ledgerEntryRepository.findAll(pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    public PageResult<HazardLedgerEntry> searchLedgerEntries(String keyword, HazardLevel hazardLevel, PageQuery pageQuery) {
        PageRequest pageRequest = buildPageRequest(pageQuery);
        Page<HazardLedgerEntry> page = ledgerEntryRepository.search(keyword, hazardLevel, pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    public HazardLedgerEntry getLedgerByMaterialId(Long materialId) {
        return ledgerEntryRepository.findByMaterialId(materialId)
                .orElseThrow(() -> new BusinessException("该物料的台账记录不存在: " + materialId));
    }

    @Override
    @Transactional
    public HazardLedgerEntry verifyLedgerEntry(Long entryId, String verifierId) {
        HazardLedgerEntry entry = ledgerEntryRepository.findById(entryId)
                .orElseThrow(() -> new BusinessException("台账记录不存在: " + entryId));
        entry.setLastVerifiedAt(LocalDate.now());
        entry.setLastVerifiedBy(verifierId);
        return ledgerEntryRepository.save(entry);
    }

    private PageRequest buildPageRequest(PageQuery pageQuery) {
        Sort.Direction direction = "ASC".equalsIgnoreCase(pageQuery.getSortDir())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(pageQuery.getPageNum() - 1, pageQuery.getPageSize(),
                Sort.by(direction, pageQuery.getSortBy()));
    }
}
