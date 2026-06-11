package com.lab.chem.material.repository;

import com.lab.chem.material.domain.MsdsDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MsdsRepository extends JpaRepository<MsdsDocument, Long> {

    List<MsdsDocument> findByMaterialId(Long materialId);
}
