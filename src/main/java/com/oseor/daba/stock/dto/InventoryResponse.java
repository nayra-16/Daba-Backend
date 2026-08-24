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
public class InventoryResponse {
    private Long id;
    private Long stockId;
    private String productName;
    private String lotNumber;
    private LocalDate inventoryDate;
    private Integer theoreticalQuantity;
    private Integer actualQuantity;
    private Integer gap;
    private String responsible;
    private Long userId;
    private String status;
    private String observations;
    private LocalDateTime createdAt;
}
