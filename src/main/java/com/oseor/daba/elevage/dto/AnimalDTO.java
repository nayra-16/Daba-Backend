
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
public class AnimalDTO {
    private Long id;

    private String tag;

    @NotBlank(message = "Type d'animal est obligatoire")
    private String type;

    private String sexe;

    private LocalDate birthDate;

    private Double weight;

    @NotNull(message = "Lot est obligatoire")
    private Long lotId;
}
