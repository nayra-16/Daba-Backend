package com.oseor.daba.production.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuttingResponse {
    private Long id;
    private Long productionLotId;
    private LocalDate cuttingDate;
    private String responsible;
    private CuttingPiecesDTO pieces;
}
