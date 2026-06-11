package com.lab.chem.procurement.domain;

import com.lab.chem.common.domain.BaseEntity;
import com.lab.chem.common.enums.ProcurementStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "inquiry_order")
public class InquiryOrder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_no", nullable = false, unique = true, length = 40)
    private String orderNo;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProcurementStatus status;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    @Column(length = 500)
    private String notes;

    @Column(name = "total_amount", precision = 14, scale = 2)
    private BigDecimal totalAmount;
}
