package com.oseor.daba.production.mapper;

import com.oseor.daba.production.dto.FinishedProductResponse;
import com.oseor.daba.production.entity.FinishedProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FinishedProductMapper {
    @Mapping(source = "productionLot.id", target = "productionLotId")
    FinishedProductResponse toDTO(FinishedProduct entity);
}
