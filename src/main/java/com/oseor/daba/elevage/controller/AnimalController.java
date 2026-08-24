
package com.oseor.daba.elevage.controller;

import com.oseor.daba.common.dto.ApiResponse;
import com.oseor.daba.elevage.dto.AnimalDTO;
import com.oseor.daba.elevage.service.AnimalService;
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
@RequestMapping("/api/animals")
@RequiredArgsConstructor
@Tag(name = "Animals", description = "APIs for animal management")
public class AnimalController {
    private final AnimalService animalService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get all animals")
    public ResponseEntity<ApiResponse<List<AnimalDTO>>> getAllAnimals() {
        return ResponseEntity.ok(ApiResponse.success(animalService.getAllAnimals()));
    }

    @GetMapping("/lot/{lotId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get animals by lot ID")
    public ResponseEntity<ApiResponse<List<AnimalDTO>>> getAnimalsByLotId(@PathVariable Long lotId) {
        return ResponseEntity.ok(ApiResponse.success(animalService.getAnimalsByLotId(lotId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Get animal by ID")
    public ResponseEntity<ApiResponse<AnimalDTO>> getAnimalById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(animalService.getAnimalById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Create a new animal")
    public ResponseEntity<ApiResponse<AnimalDTO>> createAnimal(@Valid @RequestBody AnimalDTO animalDTO) {
        return new ResponseEntity<>(ApiResponse.success("Animal créé avec succès", animalService.createAnimal(animalDTO)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Update an animal")
    public ResponseEntity<ApiResponse<AnimalDTO>> updateAnimal(@PathVariable Long id, @Valid @RequestBody AnimalDTO animalDTO) {
        return ResponseEntity.ok(ApiResponse.success("Animal mis à jour avec succès", animalService.updateAnimal(id, animalDTO)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_ELEVAGE')")
    @Operation(summary = "Delete an animal")
    public ResponseEntity<ApiResponse<Void>> deleteAnimal(@PathVariable Long id) {
        animalService.deleteAnimal(id);
        return ResponseEntity.ok(ApiResponse.success("Animal supprimé avec succès", null));
    }
}
