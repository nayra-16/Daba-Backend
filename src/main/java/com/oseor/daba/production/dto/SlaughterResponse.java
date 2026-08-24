package com.oseor.daba.production.dto;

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
public class SlaughterResponse {
    private Long id;
    private Long productionLotId;
    private LocalDate slaughterDate;
    private LocalTime slaughterTime;
    private String responsible;
    private Integer quantityReceived;
    private Integer quantitySlaughtered;
    private Integer losses;
    private String lossesReason;
    private String observations;
}
