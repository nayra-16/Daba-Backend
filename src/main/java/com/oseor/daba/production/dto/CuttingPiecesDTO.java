package com.oseor.daba.production.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuttingPiecesDTO {
    private PieceDetailDTO pouletEntier;
    private PieceDetailDTO cuisses;
    private PieceDetailDTO pilons;
    private PieceDetailDTO ailes;
    private PieceDetailDTO blancs;
    private PieceDetailDTO foies;
    private PieceDetailDTO gesiers;
    private PieceDetailDTO autres;
}
