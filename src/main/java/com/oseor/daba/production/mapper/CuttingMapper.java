package com.oseor.daba.production.mapper;

import com.oseor.daba.production.dto.CuttingCreateRequest;
import com.oseor.daba.production.dto.CuttingResponse;
import com.oseor.daba.production.entity.ProductionCutting;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CuttingPiecesMapper.class})
public interface CuttingMapper {
    @Mapping(source = "productionLot.id", target = "productionLotId")
    CuttingResponse toDTO(ProductionCutting entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productionLot", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    ProductionCutting toEntity(CuttingCreateRequest request);
}
