package com.oseor.daba.stock.dto;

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
public class StockCreateRequest {

    private Long finishedProductId;
    private Long productId;

    @NotBlank(message = "Le nom du produit est obligatoire")
    private String productName;

    @NotBlank(message = "Le numéro de lot est obligatoire")
    private String lotNumber;

    @NotBlank(message = "La catégorie est obligatoire")
    private String category;

    @NotNull(message = "La quantité disponible est obligatoire")
    @PositiveOrZero(message = "La quantité doit être >= 0")
    private Integer quantityAvailable;

    private Integer quantityReserved;

    @NotNull(message = "La quantité minimale est obligatoire")
    @PositiveOrZero(message = "La quantité minimale doit être >= 0")
    private Integer quantityMinimum;

    private Double weightKg;

    @NotBlank(message = "L'unité est obligatoire")
    private String unit;

    private Double unitPrice;
    private LocalDate dateEntree;
    private LocalDate datePeremption;
    private String location;
    private String observations;
}
