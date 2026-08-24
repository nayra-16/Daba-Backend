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
public class RawMaterialCreateRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String name;

    @NotBlank(message = "La catégorie est obligatoire")
    private String category;

    private String reference;
    private String supplier;

    @NotNull(message = "La quantité disponible est obligatoire")
    @PositiveOrZero(message = "La quantité doit être >= 0")
    private Double quantityAvailable;

    @NotNull(message = "La quantité minimale est obligatoire")
    @PositiveOrZero(message = "La quantité minimale doit être >= 0")
    private Double quantityMinimum;

    @NotBlank(message = "L'unité est obligatoire")
    private String unit;

    private Double unitPrice;
    private LocalDate dateReception;
    private LocalDate datePeremption;
    private String location;
    private String observations;
}
