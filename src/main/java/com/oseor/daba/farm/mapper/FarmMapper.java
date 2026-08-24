
package com.oseor.daba.farm.mapper;

import com.oseor.daba.farm.dto.FarmDTO;
import com.oseor.daba.farm.entity.Farm;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface FarmMapper {
    FarmDTO toDTO(Farm farm);
    Farm toEntity(FarmDTO farmDTO);
    void updateEntityFromDTO(FarmDTO farmDTO, @MappingTarget Farm farm);
}
