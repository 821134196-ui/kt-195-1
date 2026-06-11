package com.lab.chem.material.service.impl;

import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.material.domain.Supplier;
import com.lab.chem.material.repository.SupplierRepository;
import com.lab.chem.material.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    @Override
    @Transactional
    public Supplier createSupplier(Supplier supplier) {
        return supplierRepository.save(supplier);
    }

    @Override
    @Transactional
    public Supplier updateSupplier(Long id, Supplier supplier) {
        Supplier existing = supplierRepository.findById(id)
                .orElseThrow(() -> new BusinessException("供应商不存在，ID: " + id));

        if (supplier.getName() != null) {
            existing.setName(supplier.getName());
        }
        if (supplier.getContactPerson() != null) {
            existing.setContactPerson(supplier.getContactPerson());
        }
        if (supplier.getPhone() != null) {
            existing.setPhone(supplier.getPhone());
        }
        if (supplier.getEmail() != null) {
            existing.setEmail(supplier.getEmail());
        }
        if (supplier.getAddress() != null) {
            existing.setAddress(supplier.getAddress());
        }
        if (supplier.getQualificationNumber() != null) {
            existing.setQualificationNumber(supplier.getQualificationNumber());
        }
        existing.setQualified(supplier.isQualified());
        return supplierRepository.save(existing);
    }

    @Override
    public Supplier getSupplierById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new BusinessException("供应商不存在，ID: " + id));
    }

    @Override
    public List<Supplier> listQualifiedSuppliers() {
        return supplierRepository.findByIsQualified(true);
    }

    @Override
    @Transactional
    public void deleteSupplier(Long id) {
        Supplier existing = supplierRepository.findById(id)
                .orElseThrow(() -> new BusinessException("供应商不存在，ID: " + id));
        existing.setDeleted(true);
        supplierRepository.save(existing);
    }
}
