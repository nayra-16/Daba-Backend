package com.oseor.daba.production.mapper;

import com.oseor.daba.production.dto.PackagingCreateRequest;
import com.oseor.daba.production.dto.PackagingResponse;
import com.oseor.daba.production.entity.ProductionPackaging;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PackagingMapper {
    @Mapping(source = "productionLot.id", target = "productionLotId")
    PackagingResponse toDTO(ProductionPackaging entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productionLot", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    ProductionPackaging toEntity(PackagingCreateRequest request);
}
