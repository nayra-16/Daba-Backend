
package com.oseor.daba.elevage.mapper;

import com.oseor.daba.elevage.dto.VaccinationDTO;
import com.oseor.daba.elevage.entity.Vaccination;
import com.oseor.daba.elevage.repository.LotRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class VaccinationMapper {
    @Autowired
    protected LotRepository lotRepository;

    @Mapping(source = "lot.id", target = "lotId")
    public abstract VaccinationDTO toDTO(Vaccination vaccination);

    @Mapping(target = "lot", expression = "java(lotRepository.findById(vaccinationDTO.getLotId()).orElse(null))")
    public abstract Vaccination toEntity(VaccinationDTO vaccinationDTO);

    @Mapping(target = "lot", expression = "java(vaccinationDTO.getLotId() != null ? lotRepository.findById(vaccinationDTO.getLotId()).orElse(vaccination.getLot()) : vaccination.getLot())")
    public abstract void updateEntityFromDTO(VaccinationDTO vaccinationDTO, @MappingTarget Vaccination vaccination);
}
