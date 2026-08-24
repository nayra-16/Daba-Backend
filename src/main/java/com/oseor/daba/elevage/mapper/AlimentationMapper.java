
package com.oseor.daba.elevage.mapper;

import com.oseor.daba.elevage.dto.AlimentationDTO;
import com.oseor.daba.elevage.entity.Alimentation;
import com.oseor.daba.elevage.repository.LotRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class AlimentationMapper {
    @Autowired
    protected LotRepository lotRepository;

    @Mapping(source = "lot.id", target = "lotId")
    public abstract AlimentationDTO toDTO(Alimentation alimentation);

    @Mapping(target = "lot", expression = "java(lotRepository.findById(alimentationDTO.getLotId()).orElse(null))")
    public abstract Alimentation toEntity(AlimentationDTO alimentationDTO);

    @Mapping(target = "lot", expression = "java(alimentationDTO.getLotId() != null ? lotRepository.findById(alimentationDTO.getLotId()).orElse(alimentation.getLot()) : alimentation.getLot())")
    public abstract void updateEntityFromDTO(AlimentationDTO alimentationDTO, @MappingTarget Alimentation alimentation);
}
