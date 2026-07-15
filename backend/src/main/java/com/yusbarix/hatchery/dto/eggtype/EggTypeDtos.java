package com.yusbarix.hatchery.dto.eggtype;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

public class EggTypeDtos {

    @Data
    public static class EggTypeRequest {
        @NotBlank(message = "Egg type name is required")
        private String name;

        @NotNull(message = "Price is required")
        @PositiveOrZero(message = "Price cannot be negative")
        private BigDecimal price;

        private boolean active = true;
    }

    @Data
    @AllArgsConstructor
    public static class EggTypeResponse {
        private Long id;
        private String name;
        private BigDecimal price;
        private boolean active;
    }
}
