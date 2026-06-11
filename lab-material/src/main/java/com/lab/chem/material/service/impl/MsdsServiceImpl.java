package com.lab.chem.material.service.impl;

import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.material.domain.MsdsDocument;
import com.lab.chem.material.repository.MsdsRepository;
import com.lab.chem.material.service.MsdsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MsdsServiceImpl implements MsdsService {

    private final MsdsRepository msdsRepository;

    @Override
    @Transactional
    public MsdsDocument uploadMsds(MsdsDocument msdsDocument) {
        return msdsRepository.save(msdsDocument);
    }

    @Override
    public List<MsdsDocument> getMsdsByMaterialId(Long materialId) {
        return msdsRepository.findByMaterialId(materialId);
    }

    @Override
    @Transactional
    public MsdsDocument updateMsds(Long id, MsdsDocument msdsDocument) {
        MsdsDocument existing = msdsRepository.findById(id)
                .orElseThrow(() -> new BusinessException("MSDS文档不存在，ID: " + id));

        if (msdsDocument.getDocumentUrl() != null) {
            existing.setDocumentUrl(msdsDocument.getDocumentUrl());
        }
        if (msdsDocument.getVersion() != null) {
            existing.setVersion(msdsDocument.getVersion());
        }
        if (msdsDocument.getDescription() != null) {
            existing.setDescription(msdsDocument.getDescription());
        }
        return msdsRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteMsds(Long id) {
        MsdsDocument existing = msdsRepository.findById(id)
                .orElseThrow(() -> new BusinessException("MSDS文档不存在，ID: " + id));
        existing.setDeleted(true);
        msdsRepository.save(existing);
    }
}
