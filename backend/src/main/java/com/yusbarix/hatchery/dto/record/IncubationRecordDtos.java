package com.yusbarix.hatchery.dto.record;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

public class IncubationRecordDtos {

    @Data
    public static class IncubationRecordRequest {
        @NotBlank(message = "Customer name is required")
        private String customerName;

        private String eggCode;

        @NotNull(message = "Date of incubation is required")
        private LocalDate dateOfIncubation;

        @NotNull(message = "Number of eggs is required")
        @Positive(message = "Number of eggs must be greater than zero")
        private Integer numberOfEggs;

        private String engineNumber;

        @NotNull(message = "Egg type is required")
        private Long eggTypeId;

        private String phoneNumber;
        private Integer fertile;
        private Integer infertile;
        private LocalDate lockdownDate;
        private Integer successfullyHatched;
        private LocalDate dateHatched;
        private BigDecimal deposit;
        private String modeOfPayment;
        private LocalDate balanceDate;
        private BigDecimal balance;
        private String notes;
    }

    @Data
    @Builder
    @AllArgsConstructor
    public static class IncubationRecordResponse {
        private Long id;
        private Integer sn;
        private String customerName;
        private String eggCode;
        private LocalDate dateOfIncubation;
        private Integer numberOfEggs;
        private String engineNumber;
        private Long eggTypeId;
        private String eggTypeName;
        private String phoneNumber;
        private Integer fertile;
        private Integer infertile;
        private LocalDate lockdownDate;
        private Integer successfullyHatched;
        private LocalDate dateHatched;
        private BigDecimal deposit;
        private String modeOfPayment;
        private LocalDate balanceDate;
        private BigDecimal balance;
        private String notes;
        private Double hatchRatePercent;
    }
}
