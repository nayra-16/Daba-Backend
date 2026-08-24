
package com.oseor.daba.elevage.controller;

import com.oseor.daba.common.dto.ApiResponse;
import com.oseor.daba.elevage.dto.VaccinationDTO;
import com.oseor.daba.elevage.service.VaccinationService;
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
@RequestMapping("/api/vaccinations")
@RequiredArgsConstructor
@Tag(name = "Vaccinations", description = "APIs for vaccination management")
public class VaccinationController {
    private final VaccinationService vaccinationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get all vaccinations")
    public ResponseEntity<ApiResponse<List<VaccinationDTO>>> getAllVaccinations() {
        return ResponseEntity.ok(ApiResponse.success(vaccinationService.getAllVaccinations()));
    }

    @GetMapping("/lot/{lotId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get vaccinations by lot ID")
    public ResponseEntity<ApiResponse<List<VaccinationDTO>>> getVaccinationsByLotId(@PathVariable Long lotId) {
        return ResponseEntity.ok(ApiResponse.success(vaccinationService.getVaccinationsByLotId(lotId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get vaccination by ID")
    public ResponseEntity<ApiResponse<VaccinationDTO>> getVaccinationById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(vaccinationService.getVaccinationById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Create a new vaccination")
    public ResponseEntity<ApiResponse<VaccinationDTO>> createVaccination(@Valid @RequestBody VaccinationDTO vaccinationDTO) {
        return new ResponseEntity<>(ApiResponse.success("Vaccination créée avec succès", vaccinationService.createVaccination(vaccinationDTO)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Update a vaccination")
    public ResponseEntity<ApiResponse<VaccinationDTO>> updateVaccination(@PathVariable Long id, @Valid @RequestBody VaccinationDTO vaccinationDTO) {
        return ResponseEntity.ok(ApiResponse.success("Vaccination mise à jour avec succès", vaccinationService.updateVaccination(id, vaccinationDTO)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Delete a vaccination")
    public ResponseEntity<ApiResponse<Void>> deleteVaccination(@PathVariable Long id) {
        vaccinationService.deleteVaccination(id);
        return ResponseEntity.ok(ApiResponse.success("Vaccination supprimée avec succès", null));
    }
}
