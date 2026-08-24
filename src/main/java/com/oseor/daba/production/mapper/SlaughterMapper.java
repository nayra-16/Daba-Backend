package com.oseor.daba.production.mapper;

import com.oseor.daba.production.dto.SlaughterCreateRequest;
import com.oseor.daba.production.dto.SlaughterResponse;
import com.oseor.daba.production.entity.ProductionSlaughter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SlaughterMapper {
    @Mapping(source = "productionLot.id", target = "productionLotId")
    SlaughterResponse toDTO(ProductionSlaughter entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productionLot", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    ProductionSlaughter toEntity(SlaughterCreateRequest request);
}
