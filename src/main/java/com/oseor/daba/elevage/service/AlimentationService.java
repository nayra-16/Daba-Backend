
package com.oseor.daba.elevage.service;

import com.oseor.daba.elevage.dto.AlimentationDTO;
import com.oseor.daba.elevage.entity.Alimentation;
import com.oseor.daba.elevage.mapper.AlimentationMapper;
import com.oseor.daba.elevage.repository.AlimentationRepository;
import com.oseor.daba.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlimentationService {
    private final AlimentationRepository alimentationRepository;
    private final AlimentationMapper alimentationMapper;

    public List<AlimentationDTO> getAllAlimentations() {
        return alimentationRepository.findAll().stream().map(alimentationMapper::toDTO).collect(Collectors.toList());
    }

    public List<AlimentationDTO> getAlimentationsByLotId(Long lotId) {
        return alimentationRepository.findByLotId(lotId).stream().map(alimentationMapper::toDTO).collect(Collectors.toList());
    }

    public AlimentationDTO getAlimentationById(Long id) {
        Alimentation alimentation = alimentationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alimentation", "id", id));
        return alimentationMapper.toDTO(alimentation);
    }

    @Transactional
    public AlimentationDTO createAlimentation(AlimentationDTO alimentationDTO) {
        Alimentation alimentation = alimentationMapper.toEntity(alimentationDTO);
        return alimentationMapper.toDTO(alimentationRepository.save(alimentation));
    }

    @Transactional
    public AlimentationDTO updateAlimentation(Long id, AlimentationDTO alimentationDTO) {
        Alimentation alimentation = alimentationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alimentation", "id", id));
        alimentationMapper.updateEntityFromDTO(alimentationDTO, alimentation);
        return alimentationMapper.toDTO(alimentationRepository.save(alimentation));
    }

    @Transactional
    public void deleteAlimentation(Long id) {
        if (!alimentationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Alimentation", "id", id);
        }
        alimentationRepository.deleteById(id);
    }
}
