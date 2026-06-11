package com.lab.chem.material.service.impl;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.common.util.BarcodeUtil;
import com.lab.chem.material.domain.Material;
import com.lab.chem.material.repository.MaterialRepository;
import com.lab.chem.material.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class MaterialServiceImpl implements MaterialService {

    private static final Pattern CAS_PATTERN = Pattern.compile("^\\d{2,7}-\\d{2}-\\d$");

    private final MaterialRepository materialRepository;

    @Override
    @Transactional
    public Material createMaterial(Material material) {
        if (material.getCasNumber() != null && !material.getCasNumber().isBlank()) {
            validateCasNumber(material.getCasNumber());
            if (materialRepository.existsByCasNumber(material.getCasNumber())) {
                throw new BusinessException("CAS号已存在: " + material.getCasNumber());
            }
        }
        if (material.getHazardLevel() != null) {
            material.setRequiresDualPerson(material.getHazardLevel().requiresDualPerson());
        }
        material.setBarcode(BarcodeUtil.generateMaterialBarcode());
        return materialRepository.save(material);
    }

    @Override
    @Transactional
    public Material updateMaterial(Long id, Material material) {
        Material existing = materialRepository.findById(id)
                .orElseThrow(() -> new BusinessException("物料不存在，ID: " + id));

        if (material.getCasNumber() != null && !material.getCasNumber().isBlank()) {
            validateCasNumber(material.getCasNumber());
            if (!material.getCasNumber().equals(existing.getCasNumber())
                    && materialRepository.existsByCasNumber(material.getCasNumber())) {
                throw new BusinessException("CAS号已存在: " + material.getCasNumber());
            }
            existing.setCasNumber(material.getCasNumber());
        }
        if (material.getName() != null) {
            existing.setName(material.getName());
        }
        if (material.getCategory() != null) {
            existing.setCategory(material.getCategory());
        }
        if (material.getMolecularFormula() != null) {
            existing.setMolecularFormula(material.getMolecularFormula());
        }
        if (material.getHazardLevel() != null) {
            existing.setHazardLevel(material.getHazardLevel());
            existing.setRequiresDualPerson(material.getHazardLevel().requiresDualPerson());
        }
        if (material.getTempZone() != null) {
            existing.setTempZone(material.getTempZone());
        }
        if (material.getStorageCondition() != null) {
            existing.setStorageCondition(material.getStorageCondition());
        }
        if (material.getUnit() != null) {
            existing.setUnit(material.getUnit());
        }
        if (material.getSpecification() != null) {
            existing.setSpecification(material.getSpecification());
        }
        if (material.getSupplierId() != null) {
            existing.setSupplierId(material.getSupplierId());
        }
        if (material.getMsdsDocumentId() != null) {
            existing.setMsdsDocumentId(material.getMsdsDocumentId());
        }
        if (material.getLowStockThreshold() != null) {
            existing.setLowStockThreshold(material.getLowStockThreshold());
        }
        if (material.getRequisitionLimitPerMonth() != null) {
            existing.setRequisitionLimitPerMonth(material.getRequisitionLimitPerMonth());
        }
        if (material.getRequisitionFrequencyPerWeek() != null) {
            existing.setRequisitionFrequencyPerWeek(material.getRequisitionFrequencyPerWeek());
        }
        if (material.getTags() != null) {
            existing.setTags(material.getTags());
        }
        return materialRepository.save(existing);
    }

    @Override
    public Material getMaterialById(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new BusinessException("物料不存在，ID: " + id));
    }

    @Override
    public Material getMaterialByCasNumber(String casNumber) {
        return materialRepository.findByCasNumber(casNumber)
                .orElseThrow(() -> new BusinessException("物料不存在，CAS号: " + casNumber));
    }

    @Override
    public PageResult<Material> searchMaterials(PageQuery pageQuery) {
        Sort sort = Sort.by(
                "DESC".equalsIgnoreCase(pageQuery.getSortDir()) ? Sort.Direction.DESC : Sort.Direction.ASC,
                pageQuery.getSortBy()
        );
        PageRequest pageRequest = PageRequest.of(pageQuery.getPageNum() - 1, pageQuery.getPageSize(), sort);

        Page<Material> page;
        if (pageQuery.getKeyword() != null && !pageQuery.getKeyword().isBlank()) {
            page = materialRepository.findByNameContaining(pageQuery.getKeyword(), pageRequest);
        } else {
            page = materialRepository.findAll(pageRequest);
        }

        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    @Transactional
    public void deleteMaterial(Long id) {
        Material existing = materialRepository.findById(id)
                .orElseThrow(() -> new BusinessException("物料不存在，ID: " + id));
        existing.setDeleted(true);
        materialRepository.save(existing);
    }

    private void validateCasNumber(String casNumber) {
        if (!CAS_PATTERN.matcher(casNumber).matches()) {
            throw new BusinessException("CAS号格式不正确: " + casNumber);
        }
        String[] parts = casNumber.split("-");
        String digits = parts[0] + parts[1];
        int checkDigit = Integer.parseInt(parts[2]);
        int sum = 0;
        for (int i = 0; i < digits.length(); i++) {
            sum += Character.getNumericValue(digits.charAt(i)) * (i + 1);
        }
        if (sum % 10 != checkDigit) {
            throw new BusinessException("CAS号校验位不正确: " + casNumber);
        }
    }
}
