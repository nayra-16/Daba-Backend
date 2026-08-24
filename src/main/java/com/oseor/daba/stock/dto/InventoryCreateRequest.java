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
public class InventoryCreateRequest {

    @NotNull(message = "L'identifiant du stock est obligatoire")
    private Long stockId;

    @NotNull(message = "La date d'inventaire est obligatoire")
    private LocalDate inventoryDate;

    @NotNull(message = "La quantité théorique est obligatoire")
    @PositiveOrZero
    private Integer theoreticalQuantity;

    @NotNull(message = "La quantité réelle est obligatoire")
    @PositiveOrZero
    private Integer actualQuantity;

    @NotBlank(message = "Le responsable est obligatoire")
    private String responsible;

    private Long userId;

    private String observations;
}
