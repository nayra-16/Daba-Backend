
package com.oseor.daba.farm.service;

import com.oseor.daba.common.dto.PaginationRequest;
import com.oseor.daba.common.dto.PaginationResponse;
import com.oseor.daba.exception.ResourceNotFoundException;
import com.oseor.daba.farm.dto.FarmDTO;
import com.oseor.daba.farm.entity.Farm;
import com.oseor.daba.farm.mapper.FarmMapper;
import com.oseor.daba.farm.repository.FarmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FarmService {
    private final FarmRepository farmRepository;
    private final FarmMapper farmMapper;

    public PaginationResponse<FarmDTO> getAllFarms(PaginationRequest paginationRequest) {
        Sort sort = paginationRequest.getSortDir().equalsIgnoreCase("desc")
                ? Sort.by(paginationRequest.getSortBy()).descending()
                : Sort.by(paginationRequest.getSortBy()).ascending();
        Pageable pageable = PageRequest.of(paginationRequest.getPage(), paginationRequest.getSize(), sort);
        Page<Farm> farmPage = farmRepository.findAll(pageable);

        return PaginationResponse.<FarmDTO>builder()
                .content(farmPage.getContent().stream().map(farmMapper::toDTO).collect(Collectors.toList()))
                .page(farmPage.getNumber())
                .size(farmPage.getSize())
                .totalElements(farmPage.getTotalElements())
                .totalPages(farmPage.getTotalPages())
                .last(farmPage.isLast())
                .build();
    }

    public List<FarmDTO> getAllFarmsWithoutPagination() {
        return farmRepository.findAll().stream().map(farmMapper::toDTO).collect(Collectors.toList());
    }

    public FarmDTO getFarmById(Long id) {
        Farm farm = farmRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farm", "id", id));
        return farmMapper.toDTO(farm);
    }

    @Transactional
    public FarmDTO createFarm(FarmDTO farmDTO) {
        Farm farm = farmMapper.toEntity(farmDTO);
        return farmMapper.toDTO(farmRepository.save(farm));
    }

    @Transactional
    public FarmDTO updateFarm(Long id, FarmDTO farmDTO) {
        Farm farm = farmRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farm", "id", id));
        farmMapper.updateEntityFromDTO(farmDTO, farm);
        return farmMapper.toDTO(farmRepository.save(farm));
    }

    @Transactional
    public void deleteFarm(Long id) {
        if (!farmRepository.existsById(id)) {
            throw new ResourceNotFoundException("Farm", "id", id);
        }
        farmRepository.deleteById(id);
    }
}
