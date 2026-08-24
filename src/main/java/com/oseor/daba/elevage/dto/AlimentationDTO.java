
package com.oseor.daba.elevage.dto;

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
public class AlimentationDTO {
    private Long id;

    @NotNull(message = "Date d'alimentation est obligatoire")
    private LocalDate feedDate;

    @NotNull(message = "Quantité est obligatoire")
    private Double quantity;

    private String feedType;

    @NotNull(message = "Lot est obligatoire")
    private Long lotId;
}
