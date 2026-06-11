package com.lab.chem.inventory.repository;

import com.lab.chem.common.enums.MovementType;
import com.lab.chem.inventory.domain.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findByMaterialId(Long materialId);

    List<StockMovement> findByMovementType(MovementType movementType);

    List<StockMovement> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
