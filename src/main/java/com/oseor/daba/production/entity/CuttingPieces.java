package com.oseor.daba.production.entity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuttingPieces {
    // @Embedded  // Temporarily disabled for H2 compatibility
    private PieceDetail pouletEntier;
    // @Embedded  // Temporarily disabled for H2 compatibility
    private PieceDetail cuisses;
    // @Embedded  // Temporarily disabled for H2 compatibility
    private PieceDetail pilons;
    // @Embedded  // Temporarily disabled for H2 compatibility
    private PieceDetail ailes;
    // @Embedded  // Temporarily disabled for H2 compatibility
    private PieceDetail blancs;
    // @Embedded  // Temporarily disabled for H2 compatibility
    private PieceDetail foies;
    // @Embedded  // Temporarily disabled for H2 compatibility
    private PieceDetail gesiers;
    // @Embedded  // Temporarily disabled for H2 compatibility
    private PieceDetail autres;
}
