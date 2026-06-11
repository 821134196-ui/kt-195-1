package com.lab.chem.inventory.repository;

import com.lab.chem.common.enums.TempZone;
import com.lab.chem.inventory.domain.StorageLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StorageLocationRepository extends JpaRepository<StorageLocation, Long> {

    Optional<StorageLocation> findByCode(String code);

    List<StorageLocation> findByTempZone(TempZone tempZone);
}
