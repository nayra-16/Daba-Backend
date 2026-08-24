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
public class RawMaterialResponse {
    private Long id;
    private String name;
    private String category;
    private String reference;
    private String supplier;
    private Double quantityAvailable;
    private Double quantityMinimum;
    private String unit;
    private Double unitPrice;
    private LocalDate dateReception;
    private LocalDate datePeremption;
    private String location;
    private String observations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
