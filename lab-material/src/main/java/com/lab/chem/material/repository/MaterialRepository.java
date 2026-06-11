package com.lab.chem.material.repository;

import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.enums.MaterialCategory;
import com.lab.chem.material.domain.Material;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    Optional<Material> findByCasNumber(String casNumber);

    List<Material> findByCategory(MaterialCategory category);

    List<Material> findByHazardLevel(HazardLevel hazardLevel);

    List<Material> findByNameContaining(String keyword);

    Page<Material> findByNameContaining(String keyword, Pageable pageable);

    Optional<Material> findByBarcode(String barcode);

    long countByCategory(MaterialCategory category);

    boolean existsByCasNumber(String casNumber);

    boolean existsByBarcode(String barcode);
}
