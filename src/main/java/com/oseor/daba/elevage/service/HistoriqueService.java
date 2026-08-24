
package com.oseor.daba.elevage.service;

import com.oseor.daba.elevage.dto.HistoriqueDTO;
import com.oseor.daba.elevage.entity.Historique;
import com.oseor.daba.elevage.mapper.HistoriqueMapper;
import com.oseor.daba.elevage.repository.HistoriqueRepository;
import com.oseor.daba.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HistoriqueService {
    private final HistoriqueRepository historiqueRepository;
    private final HistoriqueMapper historiqueMapper;

    public List<HistoriqueDTO> getAllHistoriques() {
        return historiqueRepository.findAll().stream().map(historiqueMapper::toDTO).collect(Collectors.toList());
    }

    public List<HistoriqueDTO> getHistoriquesByLotId(Long lotId) {
        return historiqueRepository.findByLotId(lotId).stream().map(historiqueMapper::toDTO).collect(Collectors.toList());
    }

    public List<HistoriqueDTO> getHistoriquesByAnimalId(Long animalId) {
        return historiqueRepository.findByAnimalId(animalId).stream().map(historiqueMapper::toDTO).collect(Collectors.toList());
    }

    public HistoriqueDTO getHistoriqueById(Long id) {
        Historique historique = historiqueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Historique", "id", id));
        return historiqueMapper.toDTO(historique);
    }

    @Transactional
    public HistoriqueDTO createHistorique(HistoriqueDTO historiqueDTO) {
        Historique historique = historiqueMapper.toEntity(historiqueDTO);
        return historiqueMapper.toDTO(historiqueRepository.save(historique));
    }

    @Transactional
    public HistoriqueDTO updateHistorique(Long id, HistoriqueDTO historiqueDTO) {
        Historique historique = historiqueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Historique", "id", id));
        historiqueMapper.updateEntityFromDTO(historiqueDTO, historique);
        return historiqueMapper.toDTO(historiqueRepository.save(historique));
    }

    @Transactional
    public void deleteHistorique(Long id) {
        if (!historiqueRepository.existsById(id)) {
            throw new ResourceNotFoundException("Historique", "id", id);
        }
        historiqueRepository.deleteById(id);
    }
}
