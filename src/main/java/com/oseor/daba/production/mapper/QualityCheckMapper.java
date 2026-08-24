package com.oseor.daba.production.mapper;

import com.oseor.daba.production.dto.QualityCheckCreateRequest;
import com.oseor.daba.production.dto.QualityCheckResponse;
import com.oseor.daba.production.entity.ProductionQualityCheck;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface QualityCheckMapper {
    @Mapping(source = "productionLot.id", target = "productionLotId")
    QualityCheckResponse toDTO(ProductionQualityCheck entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productionLot", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    ProductionQualityCheck toEntity(QualityCheckCreateRequest request);
}
