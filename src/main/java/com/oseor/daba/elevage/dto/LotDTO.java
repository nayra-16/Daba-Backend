
package com.oseor.daba.elevage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LotDTO {
    private Long id;

    @NotBlank(message = "Nom du lot est obligatoire")
    private String name;

    @NotNull(message = "Quantité est obligatoire")
    private Integer quantity;

    private LocalDate arrivalDate;

    private String status;

    @NotNull(message = "Ferme est obligatoire")
    private Long farmId;

    private Long poulaillerId;
}
