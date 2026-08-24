package com.oseor.daba.production.mapper;

import com.oseor.daba.production.dto.ProcessingCreateRequest;
import com.oseor.daba.production.dto.ProcessingResponse;
import com.oseor.daba.production.entity.ProductionProcessing;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProcessingMapper {
    @Mapping(source = "productionLot.id", target = "productionLotId")
    ProcessingResponse toDTO(ProductionProcessing entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productionLot", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    ProductionProcessing toEntity(ProcessingCreateRequest request);
}
