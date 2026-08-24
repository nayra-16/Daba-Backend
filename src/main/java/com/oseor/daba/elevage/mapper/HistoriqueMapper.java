
package com.oseor.daba.elevage.mapper;

import com.oseor.daba.elevage.dto.HistoriqueDTO;
import com.oseor.daba.elevage.entity.Historique;
import com.oseor.daba.elevage.repository.AnimalRepository;
import com.oseor.daba.elevage.repository.LotRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class HistoriqueMapper {
    @Autowired
    protected LotRepository lotRepository;
    @Autowired
    protected AnimalRepository animalRepository;

    @Mapping(source = "lot.id", target = "lotId")
    @Mapping(source = "animal.id", target = "animalId")
    public abstract HistoriqueDTO toDTO(Historique historique);

    @Mapping(target = "lot", expression = "java(historiqueDTO.getLotId() != null ? lotRepository.findById(historiqueDTO.getLotId()).orElse(null) : null)")
    @Mapping(target = "animal", expression = "java(historiqueDTO.getAnimalId() != null ? animalRepository.findById(historiqueDTO.getAnimalId()).orElse(null) : null)")
    public abstract Historique toEntity(HistoriqueDTO historiqueDTO);

    @Mapping(target = "lot", expression = "java(historiqueDTO.getLotId() != null ? lotRepository.findById(historiqueDTO.getLotId()).orElse(historique.getLot()) : historique.getLot())")
    @Mapping(target = "animal", expression = "java(historiqueDTO.getAnimalId() != null ? animalRepository.findById(historiqueDTO.getAnimalId()).orElse(historique.getAnimal()) : historique.getAnimal())")
    public abstract void updateEntityFromDTO(HistoriqueDTO historiqueDTO, @MappingTarget Historique historique);
}
