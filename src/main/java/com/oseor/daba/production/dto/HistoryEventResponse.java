package com.oseor.daba.production.dto;

import com.oseor.daba.production.entity.ProductionStatus;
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
public class HistoryEventResponse {
    private Long id;
    private Long productionLotId;
    private LocalDate eventDate;
    private LocalTime eventTime;
    private ProductionStatus step;
    private String responsible;
    private String comment;
    // Enriched fields for timeline display
    private String elevageLotNumber;
    private String lotName;
}
