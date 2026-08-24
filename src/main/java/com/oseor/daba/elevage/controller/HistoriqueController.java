
package com.oseor.daba.elevage.controller;

import com.oseor.daba.common.dto.ApiResponse;
import com.oseor.daba.elevage.dto.HistoriqueDTO;
import com.oseor.daba.elevage.service.HistoriqueService;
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
@RequestMapping("/api/historiques")
@RequiredArgsConstructor
@Tag(name = "Historiques", description = "APIs for historique management")
public class HistoriqueController {
    private final HistoriqueService historiqueService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get all historiques")
    public ResponseEntity<ApiResponse<List<HistoriqueDTO>>> getAllHistoriques() {
        return ResponseEntity.ok(ApiResponse.success(historiqueService.getAllHistoriques()));
    }

    @GetMapping("/lot/{lotId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get historiques by lot ID")
    public ResponseEntity<ApiResponse<List<HistoriqueDTO>>> getHistoriquesByLotId(@PathVariable Long lotId) {
        return ResponseEntity.ok(ApiResponse.success(historiqueService.getHistoriquesByLotId(lotId)));
    }

    @GetMapping("/animal/{animalId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get historiques by animal ID")
    public ResponseEntity<ApiResponse<List<HistoriqueDTO>>> getHistoriquesByAnimalId(@PathVariable Long animalId) {
        return ResponseEntity.ok(ApiResponse.success(historiqueService.getHistoriquesByAnimalId(animalId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get historique by ID")
    public ResponseEntity<ApiResponse<HistoriqueDTO>> getHistoriqueById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(historiqueService.getHistoriqueById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Create a new historique")
    public ResponseEntity<ApiResponse<HistoriqueDTO>> createHistorique(@Valid @RequestBody HistoriqueDTO historiqueDTO) {
        return new ResponseEntity<>(ApiResponse.success("Historique créé avec succès", historiqueService.createHistorique(historiqueDTO)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Update a historique")
    public ResponseEntity<ApiResponse<HistoriqueDTO>> updateHistorique(@PathVariable Long id, @Valid @RequestBody HistoriqueDTO historiqueDTO) {
        return ResponseEntity.ok(ApiResponse.success("Historique mis à jour avec succès", historiqueService.updateHistorique(id, historiqueDTO)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Delete a historique")
    public ResponseEntity<ApiResponse<Void>> deleteHistorique(@PathVariable Long id) {
        historiqueService.deleteHistorique(id);
        return ResponseEntity.ok(ApiResponse.success("Historique supprimé avec succès", null));
    }
}
