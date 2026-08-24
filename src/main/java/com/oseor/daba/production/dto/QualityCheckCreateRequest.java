package com.oseor.daba.production.dto;

import com.oseor.daba.production.entity.ControlStatus;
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
public class QualityCheckCreateRequest {
    @NotNull(message = "Production lot ID is required")
    private Long productionLotId;

    @NotNull(message = "Visual control is required")
    private ControlStatus visualControl;

    @NotNull(message = "Weight control is required")
    private ControlStatus weightControl;

    @NotNull(message = "Temperature control is required")
    private ControlStatus temperatureControl;

    @NotNull(message = "Conformity is required")
    private ControlStatus conformity;

    private String comments;

    @NotNull(message = "Control date is required")
    private LocalDate controlDate;

    @NotBlank(message = "Responsible is required")
    private String responsible;
}
