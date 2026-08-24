
package com.oseor.daba.elevage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PoulaillerDTO {
    private Long id;

    @NotBlank(message = "Nom du poulailler est obligatoire")
    private String name;

    private Integer capacity;

    private String description;

    @NotNull(message = "Ferme est obligatoire")
    private Long farmId;
}
