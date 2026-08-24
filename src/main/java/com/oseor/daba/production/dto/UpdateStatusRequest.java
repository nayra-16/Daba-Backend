package com.oseor.daba.production.dto;

import com.oseor.daba.production.entity.ProductionStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateStatusRequest {
    @NotNull(message = "New status is required")
    private ProductionStatus status;
    private String responsible;
    private String comment;
}
