
package com.oseor.daba.farm.controller;

import com.oseor.daba.common.dto.ApiResponse;
import com.oseor.daba.common.dto.PaginationRequest;
import com.oseor.daba.common.dto.PaginationResponse;
import com.oseor.daba.farm.dto.FarmDTO;
import com.oseor.daba.farm.service.FarmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/farms")
@RequiredArgsConstructor
@Tag(name = "Farms", description = "APIs for farm management")
public class FarmController {
    private final FarmService farmService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get all farms with pagination")
    public ResponseEntity<ApiResponse<PaginationResponse<FarmDTO>>> getAllFarms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        PaginationRequest paginationRequest = PaginationRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDir(sortDir)
                .build();
        return ResponseEntity.ok(ApiResponse.success(farmService.getAllFarms(paginationRequest)));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get all farms without pagination")
    public ResponseEntity<ApiResponse<List<FarmDTO>>> getAllFarmsWithoutPagination() {
        return ResponseEntity.ok(ApiResponse.success(farmService.getAllFarmsWithoutPagination()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get farm by ID")
    public ResponseEntity<ApiResponse<FarmDTO>> getFarmById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(farmService.getFarmById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR')")
    @Operation(summary = "Create a new farm")
    public ResponseEntity<ApiResponse<FarmDTO>> createFarm(@Valid @RequestBody FarmDTO farmDTO) {
        return new ResponseEntity<>(ApiResponse.success("Ferme créée avec succès", farmService.createFarm(farmDTO)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR')")
    @Operation(summary = "Update a farm")
    public ResponseEntity<ApiResponse<FarmDTO>> updateFarm(@PathVariable Long id, @Valid @RequestBody FarmDTO farmDTO) {
        return ResponseEntity.ok(ApiResponse.success("Ferme mise à jour avec succès", farmService.updateFarm(id, farmDTO)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR')")
    @Operation(summary = "Delete a farm")
    public ResponseEntity<ApiResponse<Void>> deleteFarm(@PathVariable Long id) {
        farmService.deleteFarm(id);
        return ResponseEntity.ok(ApiResponse.success("Ferme supprimée avec succès", null));
    }
}
