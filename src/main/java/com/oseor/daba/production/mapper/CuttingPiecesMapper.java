package com.oseor.daba.production.mapper;

import com.oseor.daba.production.dto.CuttingPiecesDTO;
import com.oseor.daba.production.entity.CuttingPieces;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {PieceDetailMapper.class})
public interface CuttingPiecesMapper {
    CuttingPiecesDTO toDTO(CuttingPieces entity);
    CuttingPieces toEntity(CuttingPiecesDTO dto);
}
