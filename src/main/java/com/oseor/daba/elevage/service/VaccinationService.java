
package com.oseor.daba.elevage.service;

import com.oseor.daba.elevage.dto.VaccinationDTO;
import com.oseor.daba.elevage.entity.Vaccination;
import com.oseor.daba.elevage.mapper.VaccinationMapper;
import com.oseor.daba.elevage.repository.VaccinationRepository;
import com.oseor.daba.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VaccinationService {
    private final VaccinationRepository vaccinationRepository;
    private final VaccinationMapper vaccinationMapper;

    @Transactional(readOnly = true)
    public List<VaccinationDTO> getAllVaccinations() {
        return vaccinationRepository.findAll().stream().map(vaccinationMapper::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VaccinationDTO> getVaccinationsByLotId(Long lotId) {
        return vaccinationRepository.findByLotId(lotId).stream().map(vaccinationMapper::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VaccinationDTO getVaccinationById(Long id) {
        Vaccination vaccination = vaccinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccination", "id", id));
        return vaccinationMapper.toDTO(vaccination);
    }

    @Transactional
    public VaccinationDTO createVaccination(VaccinationDTO vaccinationDTO) {
        Vaccination vaccination = vaccinationMapper.toEntity(vaccinationDTO);
        return vaccinationMapper.toDTO(vaccinationRepository.save(vaccination));
    }

    @Transactional
    public VaccinationDTO updateVaccination(Long id, VaccinationDTO vaccinationDTO) {
        Vaccination vaccination = vaccinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccination", "id", id));
        vaccinationMapper.updateEntityFromDTO(vaccinationDTO, vaccination);
        return vaccinationMapper.toDTO(vaccinationRepository.save(vaccination));
    }

    @Transactional
    public void deleteVaccination(Long id) {
        if (!vaccinationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vaccination", "id", id);
        }
        vaccinationRepository.deleteById(id);
    }
}
