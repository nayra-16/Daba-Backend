
package com.oseor.daba.elevage.mapper;

import com.oseor.daba.elevage.dto.PoulaillerDTO;
import com.oseor.daba.elevage.entity.Poulailler;
import com.oseor.daba.farm.entity.Farm;
import com.oseor.daba.farm.repository.FarmRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class PoulaillerMapper {
    @Autowired
    protected FarmRepository farmRepository;

    @Mapping(source = "farm.id", target = "farmId")
    public abstract PoulaillerDTO toDTO(Poulailler poulailler);

    @Mapping(target = "farm", expression = "java(farmRepository.findById(poulaillerDTO.getFarmId()).orElse(null))")
    public abstract Poulailler toEntity(PoulaillerDTO poulaillerDTO);

    @Mapping(target = "farm", expression = "java(poulaillerDTO.getFarmId() != null ? farmRepository.findById(poulaillerDTO.getFarmId()).orElse(poulailler.getFarm()) : poulailler.getFarm())")
    public abstract void updateEntityFromDTO(PoulaillerDTO poulaillerDTO, @MappingTarget Poulailler poulailler);
}
