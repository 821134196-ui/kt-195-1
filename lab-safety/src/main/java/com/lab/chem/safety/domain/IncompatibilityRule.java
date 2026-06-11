package com.lab.chem.safety.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.AlertLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "incompatibility_rule")
public class IncompatibilityRule extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "material_category_a", nullable = false, length = 100)
    private String materialCategoryA;

    @Column(name = "material_category_b", nullable = false, length = 100)
    private String materialCategoryB;

    @Column(name = "rule_type", nullable = false, length = 50)
    private String ruleType;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertLevel severity;

    @Column(length = 200)
    private String reference;
}
