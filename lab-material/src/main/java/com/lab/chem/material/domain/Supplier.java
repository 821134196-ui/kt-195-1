package com.lab.chem.material.domain;

import com.lab.chem.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "supplier")
public class Supplier extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "contact_person", length = 64)
    private String contactPerson;

    @Column(name = "phone", length = 32)
    private String phone;

    @Column(name = "email", length = 128)
    private String email;

    @Column(name = "address", length = 256)
    private String address;

    @Column(name = "qualification_number", length = 64)
    private String qualificationNumber;

    @Column(name = "is_qualified", nullable = false)
    private boolean isQualified;
}
