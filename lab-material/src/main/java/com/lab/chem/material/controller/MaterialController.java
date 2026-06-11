package com.lab.chem.material.controller;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.domain.R;
import com.lab.chem.material.domain.Material;
import com.lab.chem.material.service.MaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @PostMapping
    public R<Material> create(@Valid @RequestBody Material material) {
        return R.ok(materialService.createMaterial(material));
    }

    @PutMapping("/{id}")
    public R<Material> update(@PathVariable Long id, @Valid @RequestBody Material material) {
        return R.ok(materialService.updateMaterial(id, material));
    }

    @GetMapping("/{id}")
    public R<Material> getById(@PathVariable Long id) {
        return R.ok(materialService.getMaterialById(id));
    }

    @GetMapping("/cas/{casNumber}")
    public R<Material> getByCasNumber(@PathVariable String casNumber) {
        return R.ok(materialService.getMaterialByCasNumber(casNumber));
    }

    @GetMapping("/search")
    public R<PageResult<Material>> search(PageQuery pageQuery) {
        return R.ok(materialService.searchMaterials(pageQuery));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return R.ok();
    }
}
