
package com.oseor.daba.elevage.controller;

import com.oseor.daba.common.dto.ApiResponse;
import com.oseor.daba.elevage.dto.AlimentationDTO;
import com.oseor.daba.elevage.service.AlimentationService;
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
@RequestMapping("/api/alimentations")
@RequiredArgsConstructor
@Tag(name = "Alimentations", description = "APIs for alimentation management")
public class AlimentationController {
    private final AlimentationService alimentationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get all alimentations")
    public ResponseEntity<ApiResponse<List<AlimentationDTO>>> getAllAlimentations() {
        return ResponseEntity.ok(ApiResponse.success(alimentationService.getAllAlimentations()));
    }

    @GetMapping("/lot/{lotId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get alimentations by lot ID")
    public ResponseEntity<ApiResponse<List<AlimentationDTO>>> getAlimentationsByLotId(@PathVariable Long lotId) {
        return ResponseEntity.ok(ApiResponse.success(alimentationService.getAlimentationsByLotId(lotId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get alimentation by ID")
    public ResponseEntity<ApiResponse<AlimentationDTO>> getAlimentationById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(alimentationService.getAlimentationById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Create a new alimentation")
    public ResponseEntity<ApiResponse<AlimentationDTO>> createAlimentation(@Valid @RequestBody AlimentationDTO alimentationDTO) {
        return new ResponseEntity<>(ApiResponse.success("Alimentation créée avec succès", alimentationService.createAlimentation(alimentationDTO)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Update an alimentation")
    public ResponseEntity<ApiResponse<AlimentationDTO>> updateAlimentation(@PathVariable Long id, @Valid @RequestBody AlimentationDTO alimentationDTO) {
        return ResponseEntity.ok(ApiResponse.success("Alimentation mise à jour avec succès", alimentationService.updateAlimentation(id, alimentationDTO)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Delete an alimentation")
    public ResponseEntity<ApiResponse<Void>> deleteAlimentation(@PathVariable Long id) {
        alimentationService.deleteAlimentation(id);
        return ResponseEntity.ok(ApiResponse.success("Alimentation supprimée avec succès", null));
    }
}
