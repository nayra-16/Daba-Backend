
package com.oseor.daba.elevage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriqueDTO {
    private Long id;

    @NotBlank(message = "Action est obligatoire")
    private String action;

    @NotNull(message = "Date d'événement est obligatoire")
    private LocalDateTime eventDate;

    private String details;

    private Long lotId;

    private Long animalId;
}
