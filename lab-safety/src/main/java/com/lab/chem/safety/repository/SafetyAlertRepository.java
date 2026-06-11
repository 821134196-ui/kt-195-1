package com.lab.chem.safety.repository;

import com.lab.chem.common.enums.AlertType;
import com.lab.chem.common.enums.AlertLevel;
import com.lab.chem.safety.domain.SafetyAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SafetyAlertRepository extends JpaRepository<SafetyAlert, Long> {

    Page<SafetyAlert> findByIsResolvedFalseAndDeletedFalse(Pageable pageable);

    List<SafetyAlert> findByLocationIdAndIsResolvedFalseAndDeletedFalse(Long locationId);

    List<SafetyAlert> findByAlertTypeAndIsResolvedFalseAndDeletedFalse(AlertType alertType);

    Page<SafetyAlert> findByDeletedFalse(Pageable pageable);
}
