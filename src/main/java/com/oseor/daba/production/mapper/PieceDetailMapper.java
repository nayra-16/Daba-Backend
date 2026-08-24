package com.oseor.daba.production.mapper;

import com.oseor.daba.production.dto.PieceDetailDTO;
import com.oseor.daba.production.entity.PieceDetail;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PieceDetailMapper {
    PieceDetailDTO toDTO(PieceDetail entity);
    PieceDetail toEntity(PieceDetailDTO dto);
}
