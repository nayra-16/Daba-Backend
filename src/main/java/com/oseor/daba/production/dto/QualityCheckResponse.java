package com.oseor.daba.production.dto;

import com.oseor.daba.production.entity.ControlStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QualityCheckResponse {
    private Long id;
    private Long productionLotId;
    private ControlStatus visualControl;
    private ControlStatus weightControl;
    private ControlStatus temperatureControl;
    private ControlStatus conformity;
    private String comments;
    private LocalDate controlDate;
    private String responsible;
}
