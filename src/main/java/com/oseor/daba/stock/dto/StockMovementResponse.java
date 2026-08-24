package com.oseor.daba.stock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockMovementResponse {
    private Long id;
    private Long stockId;
    private String productName;
    private String lotNumber;
    private String movementType;
    private Integer quantity;
    private Double weightKg;
    private LocalDate movementDate;
    private LocalTime movementTime;
    private String reference;
    private String reason;
    private String responsible;
    private Long userId;
    private String observations;
    private LocalDateTime createdAt;
}
