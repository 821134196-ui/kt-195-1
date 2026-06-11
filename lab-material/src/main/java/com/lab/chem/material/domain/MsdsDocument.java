package com.lab.chem.material.domain;

import com.lab.chem.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "msds_document")
public class MsdsDocument extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "document_url", nullable = false, length = 512)
    private String documentUrl;

    @Column(name = "version", length = 32)
    private String version;

    @Column(name = "description", length = 512)
    private String description;
}
