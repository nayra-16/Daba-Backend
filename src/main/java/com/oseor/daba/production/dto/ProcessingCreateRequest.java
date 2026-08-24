package com.oseor.daba.production.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessingCreateRequest {
    @NotNull(message = "Production lot ID is required")
    private Long productionLotId;

    @NotBlank(message = "Product name is required")
    private String productName;

    @NotNull(message = "Quantity is required")
    @PositiveOrZero(message = "Quantity must be >= 0")
    private Integer quantity;

    @NotNull(message = "Weight is required")
    @PositiveOrZero(message = "Weight must be >= 0")
    private Double weight;

    @NotNull(message = "Processing date is required")
    private LocalDate processingDate;

    @NotBlank(message = "Responsible is required")
    private String responsible;

    private String observations;
}
