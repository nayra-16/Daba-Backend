package com.oseor.daba.stock.mapper;

import com.oseor.daba.stock.dto.InventoryCreateRequest;
import com.oseor.daba.stock.dto.InventoryResponse;
import com.oseor.daba.stock.entity.Inventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryMapper {

    @Mapping(source = "stock.id", target = "stockId")
    @Mapping(source = "stock.productName", target = "productName")
    @Mapping(source = "stock.lotNumber", target = "lotNumber")
    InventoryResponse toDTO(Inventory entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "stock", ignore = true)
    @Mapping(target = "gap", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Inventory toEntity(InventoryCreateRequest request);
}
