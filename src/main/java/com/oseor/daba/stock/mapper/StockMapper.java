package com.oseor.daba.stock.mapper;

import com.oseor.daba.stock.dto.StockCreateRequest;
import com.oseor.daba.stock.dto.StockResponse;
import com.oseor.daba.stock.entity.Stock;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockMapper {

    @Mapping(source = "finishedProduct.id", target = "finishedProductId")
    StockResponse toDTO(Stock entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "finishedProduct", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Stock toEntity(StockCreateRequest request);
}
