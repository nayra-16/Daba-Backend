
package com.oseor.daba.elevage.controller;

import com.oseor.daba.common.dto.ApiResponse;
import com.oseor.daba.elevage.dto.PoulaillerDTO;
import com.oseor.daba.elevage.service.PoulaillerService;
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
@RequestMapping("/api/poulaillers")
@RequiredArgsConstructor
@Tag(name = "Poulaillers", description = "APIs for poulailler management")
public class PoulaillerController {
    private final PoulaillerService poulaillerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get all poulaillers")
    public ResponseEntity<ApiResponse<List<PoulaillerDTO>>> getAllPoulaillers() {
        return ResponseEntity.ok(ApiResponse.success(poulaillerService.getAllPoulaillers()));
    }

    @GetMapping("/farm/{farmId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get poulaillers by farm ID")
    public ResponseEntity<ApiResponse<List<PoulaillerDTO>>> getPoulaillersByFarmId(@PathVariable Long farmId) {
        return ResponseEntity.ok(ApiResponse.success(poulaillerService.getPoulaillersByFarmId(farmId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get poulailler by ID")
    public ResponseEntity<ApiResponse<PoulaillerDTO>> getPoulaillerById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(poulaillerService.getPoulaillerById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Create a new poulailler")
    public ResponseEntity<ApiResponse<PoulaillerDTO>> createPoulailler(@Valid @RequestBody PoulaillerDTO poulaillerDTO) {
        return new ResponseEntity<>(ApiResponse.success("Poulailler créé avec succès", poulaillerService.createPoulailler(poulaillerDTO)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Update a poulailler")
    public ResponseEntity<ApiResponse<PoulaillerDTO>> updatePoulailler(@PathVariable Long id, @Valid @RequestBody PoulaillerDTO poulaillerDTO) {
        return ResponseEntity.ok(ApiResponse.success("Poulailler mis à jour avec succès", poulaillerService.updatePoulailler(id, poulaillerDTO)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Delete a poulailler")
    public ResponseEntity<ApiResponse<Void>> deletePoulailler(@PathVariable Long id) {
        poulaillerService.deletePoulailler(id);
        return ResponseEntity.ok(ApiResponse.success("Poulailler supprimé avec succès", null));
    }
}
