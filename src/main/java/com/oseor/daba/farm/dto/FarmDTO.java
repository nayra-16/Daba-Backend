
package com.oseor.daba.farm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmDTO {
    private Long id;

    @NotBlank(message = "Nom de la ferme est obligatoire")
    private String name;

    private String address;

    private String phone;

    private String email;
}
