package com.oseor.daba.stock.mapper;

import com.oseor.daba.stock.dto.RawMaterialCreateRequest;
import com.oseor.daba.stock.dto.RawMaterialResponse;
import com.oseor.daba.stock.entity.RawMaterial;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RawMaterialMapper {

    RawMaterialResponse toDTO(RawMaterial entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    RawMaterial toEntity(RawMaterialCreateRequest request);
}
