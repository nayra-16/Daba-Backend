
package com.oseor.daba.elevage.service;

import com.oseor.daba.elevage.dto.PoulaillerDTO;
import com.oseor.daba.elevage.entity.Poulailler;
import com.oseor.daba.elevage.mapper.PoulaillerMapper;
import com.oseor.daba.elevage.repository.PoulaillerRepository;
import com.oseor.daba.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PoulaillerService {
    private final PoulaillerRepository poulaillerRepository;
    private final PoulaillerMapper poulaillerMapper;

    @Transactional(readOnly = true)
    public List<PoulaillerDTO> getAllPoulaillers() {
        return poulaillerRepository.findAll().stream().map(poulaillerMapper::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PoulaillerDTO> getPoulaillersByFarmId(Long farmId) {
        return poulaillerRepository.findByFarmId(farmId).stream().map(poulaillerMapper::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PoulaillerDTO getPoulaillerById(Long id) {
        Poulailler poulailler = poulaillerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poulailler", "id", id));
        return poulaillerMapper.toDTO(poulailler);
    }

    @Transactional
    public PoulaillerDTO createPoulailler(PoulaillerDTO poulaillerDTO) {
        Poulailler poulailler = poulaillerMapper.toEntity(poulaillerDTO);
        return poulaillerMapper.toDTO(poulaillerRepository.save(poulailler));
    }

    @Transactional
    public PoulaillerDTO updatePoulailler(Long id, PoulaillerDTO poulaillerDTO) {
        Poulailler poulailler = poulaillerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poulailler", "id", id));
        poulaillerMapper.updateEntityFromDTO(poulaillerDTO, poulailler);
        return poulaillerMapper.toDTO(poulaillerRepository.save(poulailler));
    }

    @Transactional
    public void deletePoulailler(Long id) {
        if (!poulaillerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Poulailler", "id", id);
        }
        poulaillerRepository.deleteById(id);
    }
}
