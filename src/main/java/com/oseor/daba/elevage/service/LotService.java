package com.oseor.daba.elevage.service;

import com.oseor.daba.elevage.dto.LotDTO;
import com.oseor.daba.elevage.entity.Lot;
import com.oseor.daba.elevage.mapper.LotMapper;
import com.oseor.daba.elevage.repository.LotRepository;
import com.oseor.daba.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LotService {
    private final LotRepository lotRepository;
    private final LotMapper lotMapper;

    @Transactional(readOnly = true)
    public List<LotDTO> getAllLots() {
        log.info("[LOTS_BACKEND] getAllLots START");
        List<Lot> lots = lotRepository.findAll();
        log.info("[LOTS_BACKEND] findAll terminé. Nombre de lots : {}", lots.size());
        List<LotDTO> dtos = lots.stream().map(lotMapper::toDTO).collect(Collectors.toList());
        log.info("[LOTS_BACKEND] mapping DTO terminé");
        return dtos;
    }

    @Transactional(readOnly = true)
    public List<LotDTO> getLotsByFarmId(Long farmId) {
        return lotRepository.findByFarmId(farmId).stream().map(lotMapper::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LotDTO getLotById(Long id) {
        Lot lot = lotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lot", "id", id));
        return lotMapper.toDTO(lot);
    }

    @Transactional
    public LotDTO createLot(LotDTO lotDTO) {
        Lot lot = lotMapper.toEntity(lotDTO);
        return lotMapper.toDTO(lotRepository.save(lot));
    }

    @Transactional
    public LotDTO updateLot(Long id, LotDTO lotDTO) {
        Lot lot = lotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lot", "id", id));
        lotMapper.updateEntityFromDTO(lotDTO, lot);
        return lotMapper.toDTO(lotRepository.save(lot));
    }

    @Transactional
    public void deleteLot(Long id) {
        if (!lotRepository.existsById(id)) {
            throw new ResourceNotFoundException("Lot", "id", id);
        }
        lotRepository.deleteById(id);
    }
}
