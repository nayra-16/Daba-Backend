package com.oseor.daba.production.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlaughterCreateRequest {
    @NotNull(message = "Production lot ID is required")
    private Long productionLotId;

    @NotNull(message = "Slaughter date is required")
    private LocalDate slaughterDate;

    private LocalTime slaughterTime;

    @NotBlank(message = "Responsible is required")
    private String responsible;

    @NotNull(message = "Quantity received is required")
    @PositiveOrZero(message = "Quantity received must be >= 0")
    private Integer quantityReceived;

    @NotNull(message = "Quantity slaughtered is required")
    @PositiveOrZero(message = "Quantity slaughtered must be >= 0")
    private Integer quantitySlaughtered;

    @NotNull(message = "Losses is required")
    @PositiveOrZero(message = "Losses must be >= 0")
    private Integer losses;

    private String lossesReason;

    private String observations;
}
