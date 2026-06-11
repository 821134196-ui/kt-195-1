package com.lab.chem.compliance.domain;

import com.lab.chem.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "inspection_record")
public class InspectionRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(name = "check_item", nullable = false, length = 256)
    private String checkItem;

    @Column(name = "result", nullable = false)
    private Boolean result;

    @Column(name = "remark", length = 512)
    private String remark;

    @Column(name = "photo_url", length = 512)
    private String photoUrl;
}
