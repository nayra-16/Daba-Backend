package com.oseor.daba.stock.dto;

import com.oseor.daba.stock.entity.StockMovementType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class StockMovementRequest {

    @NotNull(message = "L'identifiant du stock est obligatoire")
    private Long stockId;

    @NotNull(message = "Le type de mouvement est obligatoire")
    private StockMovementType movementType;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être > 0")
    private Integer quantity;

    private Double weightKg;

    @NotNull(message = "La date est obligatoire")
    private LocalDate movementDate;

    private LocalTime movementTime;

    private String reference;

    private String reason;

    @NotBlank(message = "Le responsable est obligatoire")
    private String responsible;

    private Long userId;

    private String observations;
}
