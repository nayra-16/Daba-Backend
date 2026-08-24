package com.oseor.daba.production.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuttingCreateRequest {
    @NotNull(message = "Production lot ID is required")
    private Long productionLotId;

    @NotNull(message = "Cutting date is required")
    private LocalDate cuttingDate;

    @NotBlank(message = "Responsible is required")
    private String responsible;

    @NotNull(message = "Pieces are required")
    @Valid
    private CuttingPiecesDTO pieces;
}
