package com.oseor.daba.stock.mapper;

import com.oseor.daba.stock.dto.StockMovementRequest;
import com.oseor.daba.stock.dto.StockMovementResponse;
import com.oseor.daba.stock.entity.StockMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockMovementMapper {

    @Mapping(source = "stock.id", target = "stockId")
    @Mapping(source = "stock.productName", target = "productName")
    @Mapping(source = "stock.lotNumber", target = "lotNumber")
    @Mapping(source = "movementType", target = "movementType")
    StockMovementResponse toDTO(StockMovement entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "stock", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    StockMovement toEntity(StockMovementRequest request);
}
