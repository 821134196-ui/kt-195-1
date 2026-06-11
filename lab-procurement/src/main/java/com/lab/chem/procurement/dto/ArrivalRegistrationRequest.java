package com.lab.chem.procurement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ArrivalRegistrationRequest {

    @NotNull
    private Long inquiryOrderId;

    @NotBlank
    private String acceptedBy;

    private String notes;

    private LocalDateTime arrivedAt;

    @NotNull
    private List<ArrivalItem> items;

    @Getter
    @Setter
    public static class ArrivalItem {

        @NotNull
        private Long inquiryItemId;

        @NotNull
        private Long materialId;

        @NotBlank
        private String batchNo;

        @NotNull
        private BigDecimal quantity;

        private String unit;
    }
}
