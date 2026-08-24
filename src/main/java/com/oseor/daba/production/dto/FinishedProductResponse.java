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
public class FinishedProductResponse {
    private Long id;
    private Long productionLotId;
    private String productName;
    private String lotNumber;
    private String elevageLotNumber;
    private LocalDate dateFabrication;
    private LocalDate dateLimite;
    private Integer quantity;
    private Double weight;
    private String status;
    private Integer stock;
}
