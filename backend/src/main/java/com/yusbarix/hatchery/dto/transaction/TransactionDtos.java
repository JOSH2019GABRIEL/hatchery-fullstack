package com.yusbarix.hatchery.dto.transaction;

import com.yusbarix.hatchery.model.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionDtos {

    @Data
    public static class TransactionRequest {
        @NotNull(message = "Transaction type is required")
        private TransactionType type;

        @NotBlank(message = "Name/source is required")
        private String name;

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than zero")
        private BigDecimal amount;

        @NotNull(message = "Date is required")
        private LocalDate date;

        private String remarks;
    }

    @Data
    @AllArgsConstructor
    public static class TransactionResponse {
        private Long id;
        private TransactionType type;
        private String name;
        private BigDecimal amount;
        private LocalDate date;
        private String remarks;
    }
}
