package com.oseor.daba.stock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockAlertResponse {
    private Long id;
    private Long stockId;
    private String productName;
    private Long rawMaterialId;
    private String rawMaterialName;
    private String alertType;
    private String alertLevel;
    private String message;
    private Double thresholdValue;
    private Double currentValue;
    private LocalDate alertDate;
    private boolean resolved;
    private String resolvedBy;
    private LocalDateTime createdAt;
}
