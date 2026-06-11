package com.lab.chem.material.controller;

import com.lab.chem.common.domain.R;
import com.lab.chem.material.domain.Supplier;
import com.lab.chem.material.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping
    public R<Supplier> create(@Valid @RequestBody Supplier supplier) {
        return R.ok(supplierService.createSupplier(supplier));
    }

    @PutMapping("/{id}")
    public R<Supplier> update(@PathVariable Long id, @Valid @RequestBody Supplier supplier) {
        return R.ok(supplierService.updateSupplier(id, supplier));
    }

    @GetMapping("/{id}")
    public R<Supplier> getById(@PathVariable Long id) {
        return R.ok(supplierService.getSupplierById(id));
    }

    @GetMapping("/qualified")
    public R<List<Supplier>> listQualified() {
        return R.ok(supplierService.listQualifiedSuppliers());
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return R.ok();
    }
}
