
package com.oseor.daba.elevage.mapper;

import com.oseor.daba.elevage.dto.AnimalDTO;
import com.oseor.daba.elevage.entity.Animal;
import com.oseor.daba.elevage.repository.LotRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class AnimalMapper {
    @Autowired
    protected LotRepository lotRepository;

    @Mapping(source = "lot.id", target = "lotId")
    public abstract AnimalDTO toDTO(Animal animal);

    @Mapping(target = "lot", expression = "java(lotRepository.findById(animalDTO.getLotId()).orElse(null))")
    public abstract Animal toEntity(AnimalDTO animalDTO);

    @Mapping(target = "lot", expression = "java(animalDTO.getLotId() != null ? lotRepository.findById(animalDTO.getLotId()).orElse(animal.getLot()) : animal.getLot())")
    public abstract void updateEntityFromDTO(AnimalDTO animalDTO, @MappingTarget Animal animal);
}
