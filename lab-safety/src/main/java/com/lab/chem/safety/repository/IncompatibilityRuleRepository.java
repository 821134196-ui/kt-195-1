package com.lab.chem.safety.repository;

import com.lab.chem.safety.domain.IncompatibilityRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncompatibilityRuleRepository extends JpaRepository<IncompatibilityRule, Long> {

    List<IncompatibilityRule> findByDeletedFalse();

    @Query("SELECT r FROM IncompatibilityRule r WHERE r.deleted = false " +
            "AND ((r.materialCategoryA = :categoryA AND r.materialCategoryB = :categoryB) " +
            "OR (r.materialCategoryA = :categoryB AND r.materialCategoryB = :categoryA))")
    List<IncompatibilityRule> findRulesBetween(@Param("categoryA") String categoryA, @Param("categoryB") String categoryB);

    @Query("SELECT r FROM IncompatibilityRule r WHERE r.deleted = false " +
            "AND (r.materialCategoryA IN :categories OR r.materialCategoryB IN :categories)")
    List<IncompatibilityRule> findRulesInvolvingCategories(@Param("categories") List<String> categories);
}
