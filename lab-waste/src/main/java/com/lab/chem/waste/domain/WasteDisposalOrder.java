package com.lab.chem.waste.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.WasteStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "waste_disposal_order", uniqueConstraints = {
        @UniqueConstraint(name = "uk_disposal_no", columnNames = "disposal_no")
})
public class WasteDisposalOrder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "disposal_no", nullable = false, unique = true, length = 64)
    private String disposalNo;

    @Column(name = "disposal_company_id", nullable = false)
    private Long disposalCompanyId;

    @Column(name = "disposal_company_name", nullable = false, length = 128)
    private String disposalCompanyName;

    @Column(name = "waste_record_ids", nullable = false, length = 1024)
    private String wasteRecordIds;

    @Column(name = "total_weight", nullable = false, precision = 12, scale = 4)
    private BigDecimal totalWeight;

    @Column(name = "pickup_date", nullable = false)
    private LocalDate pickupDate;

    @Column(name = "transport_vehicle", length = 64)
    private String transportVehicle;

    @Column(name = "transport_driver", length = 64)
    private String transportDriver;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private WasteStatus status;

    @Column(name = "certificate_no", length = 64)
    private String certificateNo;
}
