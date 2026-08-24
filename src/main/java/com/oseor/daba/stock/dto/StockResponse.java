package com.oseor.daba.stock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockResponse {
    private Long id;
    private Long finishedProductId;
    private Long productId;
    private String productName;
    private String lotNumber;
    private String category;
    private Integer quantityAvailable;
    private Integer quantityReserved;
    private Integer quantityMinimum;
    private Double weightKg;
    private String unit;
    private Double unitPrice;
    private LocalDate dateEntree;
    private LocalDate datePeremption;
    private String location;
    private String observations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
