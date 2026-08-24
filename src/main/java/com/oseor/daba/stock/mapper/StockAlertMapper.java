package com.oseor.daba.stock.mapper;

import com.oseor.daba.stock.dto.StockAlertResponse;
import com.oseor.daba.stock.entity.StockAlert;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockAlertMapper {

    @Mapping(source = "stock.id", target = "stockId")
    @Mapping(source = "stock.productName", target = "productName")
    @Mapping(source = "rawMaterial.id", target = "rawMaterialId")
    @Mapping(source = "rawMaterial.name", target = "rawMaterialName")
    @Mapping(source = "alertLevel", target = "alertLevel")
    StockAlertResponse toDTO(StockAlert entity);
}
