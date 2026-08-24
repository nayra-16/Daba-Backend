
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
public class VaccinationDTO {
    private Long id;

    @NotBlank(message = "Nom de la vaccination est obligatoire")
    private String name;

    @NotNull(message = "Date de vaccination est obligatoire")
    private LocalDate vaccinationDate;

    private String description;

    @NotNull(message = "Lot est obligatoire")
    private Long lotId;
}
