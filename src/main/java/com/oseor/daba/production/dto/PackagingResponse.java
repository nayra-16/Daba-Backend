package com.oseor.daba.production.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PackagingResponse {
    private Long id;
    private Long productionLotId;
    private String packagingType;
    private Integer quantity;
    private Double weight;
    private LocalDate packagingDate;
    private String responsible;
    private String productionLotNumber;
}
