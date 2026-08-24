package com.oseor.daba.production.mapper;

import com.oseor.daba.production.dto.HistoryEventResponse;
import com.oseor.daba.production.entity.ProductionHistoryEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HistoryEventMapper {
    @Mapping(source = "productionLot.id", target = "productionLotId")
    HistoryEventResponse toDTO(ProductionHistoryEvent entity);
}
