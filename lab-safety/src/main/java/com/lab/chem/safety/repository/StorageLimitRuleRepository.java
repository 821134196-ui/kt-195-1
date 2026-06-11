package com.lab.chem.safety.repository;

import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.enums.TempZone;
import com.lab.chem.safety.domain.StorageLimitRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StorageLimitRuleRepository extends JpaRepository<StorageLimitRule, Long> {

    List<StorageLimitRule> findByDeletedFalse();

    Optional<StorageLimitRule> findByHazardLevelAndTempZoneAndDeletedFalse(HazardLevel hazardLevel, TempZone tempZone);

    List<StorageLimitRule> findByHazardLevelAndDeletedFalse(HazardLevel hazardLevel);
}
