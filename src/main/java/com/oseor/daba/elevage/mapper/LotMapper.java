
package com.oseor.daba.elevage.mapper;

import com.oseor.daba.elevage.dto.LotDTO;
import com.oseor.daba.elevage.entity.Lot;
import com.oseor.daba.elevage.repository.PoulaillerRepository;
import com.oseor.daba.farm.repository.FarmRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class LotMapper {
    @Autowired
    protected FarmRepository farmRepository;
    @Autowired
    protected PoulaillerRepository poulaillerRepository;

    @Mapping(source = "farm.id", target = "farmId")
    @Mapping(source = "poulailler.id", target = "poulaillerId")
    public abstract LotDTO toDTO(Lot lot);

    @Mapping(target = "farm", expression = "java(farmRepository.findById(lotDTO.getFarmId()).orElse(null))")
    @Mapping(target = "poulailler", expression = "java(lotDTO.getPoulaillerId() != null ? poulaillerRepository.findById(lotDTO.getPoulaillerId()).orElse(null) : null)")
    public abstract Lot toEntity(LotDTO lotDTO);

    @Mapping(target = "farm", expression = "java(lotDTO.getFarmId() != null ? farmRepository.findById(lotDTO.getFarmId()).orElse(lot.getFarm()) : lot.getFarm())")
    @Mapping(target = "poulailler", expression = "java(lotDTO.getPoulaillerId() != null ? poulaillerRepository.findById(lotDTO.getPoulaillerId()).orElse(lot.getPoulailler()) : lot.getPoulailler())")
    public abstract void updateEntityFromDTO(LotDTO lotDTO, @MappingTarget Lot lot);
}
