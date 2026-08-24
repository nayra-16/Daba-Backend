
package com.oseor.daba.elevage.controller;

import com.oseor.daba.common.dto.ApiResponse;
import com.oseor.daba.elevage.dto.LotDTO;
import com.oseor.daba.elevage.service.LotService;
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
@RequestMapping("/api/lots")
@RequiredArgsConstructor
@Tag(name = "Lots", description = "APIs for lot management")
public class LotController {
    private final LotService lotService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get all lots")
    public ResponseEntity<ApiResponse<List<LotDTO>>> getAllLots() {
        return ResponseEntity.ok(ApiResponse.success(lotService.getAllLots()));
    }

    @GetMapping("/farm/{farmId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get lots by farm ID")
    public ResponseEntity<ApiResponse<List<LotDTO>>> getLotsByFarmId(@PathVariable Long farmId) {
        return ResponseEntity.ok(ApiResponse.success(lotService.getLotsByFarmId(farmId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get lot by ID")
    public ResponseEntity<ApiResponse<LotDTO>> getLotById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(lotService.getLotById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Create a new lot")
    public ResponseEntity<ApiResponse<LotDTO>> createLot(@Valid @RequestBody LotDTO lotDTO) {
        return new ResponseEntity<>(ApiResponse.success("Lot créé avec succès", lotService.createLot(lotDTO)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Update a lot")
    public ResponseEntity<ApiResponse<LotDTO>> updateLot(@PathVariable Long id, @Valid @RequestBody LotDTO lotDTO) {
        return ResponseEntity.ok(ApiResponse.success("Lot mis à jour avec succès", lotService.updateLot(id, lotDTO)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Delete a lot")
    public ResponseEntity<ApiResponse<Void>> deleteLot(@PathVariable Long id) {
        lotService.deleteLot(id);
        return ResponseEntity.ok(ApiResponse.success("Lot supprimé avec succès", null));
    }
}
