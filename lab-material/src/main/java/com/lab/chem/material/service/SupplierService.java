package com.lab.chem.material.service;

import com.lab.chem.material.domain.Supplier;

import java.util.List;

public interface SupplierService {

    Supplier createSupplier(Supplier supplier);

    Supplier updateSupplier(Long id, Supplier supplier);

    Supplier getSupplierById(Long id);

    List<Supplier> listQualifiedSuppliers();

    void deleteSupplier(Long id);
}
