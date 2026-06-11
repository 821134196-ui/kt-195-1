package com.lab.chem.requisition.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.DualPersonState;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "dual_person_verification")
public class DualPersonVerification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "first_person_id", length = 64)
    private String firstPersonId;

    @Column(name = "first_person_name", length = 64)
    private String firstPersonName;

    @Column(name = "first_verified_at")
    private LocalDateTime firstVerifiedAt;

    @Column(name = "second_person_id", length = 64)
    private String secondPersonId;

    @Column(name = "second_person_name", length = 64)
    private String secondPersonName;

    @Column(name = "second_verified_at")
    private LocalDateTime secondVerifiedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false, length = 32)
    private DualPersonState state;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
}
