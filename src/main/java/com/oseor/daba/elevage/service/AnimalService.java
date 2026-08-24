
package com.oseor.daba.elevage.service;

import com.oseor.daba.elevage.dto.AnimalDTO;
import com.oseor.daba.elevage.entity.Animal;
import com.oseor.daba.elevage.mapper.AnimalMapper;
import com.oseor.daba.elevage.repository.AnimalRepository;
import com.oseor.daba.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnimalService {
    private final AnimalRepository animalRepository;
    private final AnimalMapper animalMapper;

    public List<AnimalDTO> getAllAnimals() {
        return animalRepository.findAll().stream().map(animalMapper::toDTO).collect(Collectors.toList());
    }

    public List<AnimalDTO> getAnimalsByLotId(Long lotId) {
        return animalRepository.findByLotId(lotId).stream().map(animalMapper::toDTO).collect(Collectors.toList());
    }

    public AnimalDTO getAnimalById(Long id) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal", "id", id));
        return animalMapper.toDTO(animal);
    }

    @Transactional
    public AnimalDTO createAnimal(AnimalDTO animalDTO) {
        Animal animal = animalMapper.toEntity(animalDTO);
        return animalMapper.toDTO(animalRepository.save(animal));
    }

    @Transactional
    public AnimalDTO updateAnimal(Long id, AnimalDTO animalDTO) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal", "id", id));
        animalMapper.updateEntityFromDTO(animalDTO, animal);
        return animalMapper.toDTO(animalRepository.save(animal));
    }

    @Transactional
    public void deleteAnimal(Long id) {
        if (!animalRepository.existsById(id)) {
            throw new ResourceNotFoundException("Animal", "id", id);
        }
        animalRepository.deleteById(id);
    }
}
