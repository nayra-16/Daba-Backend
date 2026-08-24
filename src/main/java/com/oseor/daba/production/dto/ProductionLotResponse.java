package com.oseor.daba.production.dto;

import com.oseor.daba.production.entity.ProductionStatus;
import com.oseor.daba.production.entity.QualityStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionLotResponse {
    private Long id;
    private Long elevageLotId;
    private String elevageLotNumber;
    private String name;
    private Integer quantity;
    private Double weight;
    private LocalDate dateFabrication;
    private LocalDate dateLimite;
    private String responsible;
    private ProductionStatus status;
    private QualityStatus qualityStatus;
    private String observations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private SlaughterResponse slaughter;
    private CuttingResponse cutting;
    private ProcessingResponse processing;
    private PackagingResponse packaging;
    private QualityCheckResponse qualityCheck;
    private List<HistoryEventResponse> history;
}
