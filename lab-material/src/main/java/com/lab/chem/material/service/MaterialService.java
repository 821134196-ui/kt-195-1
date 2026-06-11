package com.lab.chem.material.service;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.material.domain.Material;

public interface MaterialService {

    Material createMaterial(Material material);

    Material updateMaterial(Long id, Material material);

    Material getMaterialById(Long id);

    Material getMaterialByCasNumber(String casNumber);

    PageResult<Material> searchMaterials(PageQuery pageQuery);

    void deleteMaterial(Long id);
}
