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
public class ProcessingResponse {
    private Long id;
    private Long productionLotId;
    private String productName;
    private Integer quantity;
    private Double weight;
    private LocalDate processingDate;
    private String responsible;
    private String observations;
}
