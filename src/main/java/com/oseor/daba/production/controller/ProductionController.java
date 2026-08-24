package com.oseor.daba.production.controller;

import com.oseor.daba.common.dto.ApiResponse;
import com.oseor.daba.production.dto.*;
import com.oseor.daba.production.entity.ProductionStatus;
import com.oseor.daba.production.service.ProductionService;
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
@RequestMapping("/api/production")
@RequiredArgsConstructor
@Tag(name = "Production", description = "APIs for production workflow management")
public class ProductionController {

    private final ProductionService productionService;

    // =========================================================
    // Dashboard
    // =========================================================
    @GetMapping("/dashboard/stats")
    @PreAuthorize("hasAuthority('PRODUCTION_READ')")
    @Operation(summary = "Get production dashboard statistics")
    public ResponseEntity<ApiResponse<ProductionDashboardDTO>> getDashboardStats() {
        return ResponseEntity.ok(ApiResponse.success(productionService.getDashboardStats()));
    }

    // =========================================================
    // Production Lots
    // =========================================================
    @GetMapping("/lots")
    @PreAuthorize("hasAuthority('PRODUCTION_READ')")
    @Operation(summary = "Get all production lots, optionally filtered by status")
    public ResponseEntity<ApiResponse<List<ProductionLotResponse>>> getAllLots(
            @RequestParam(required = false) ProductionStatus status) {
        return ResponseEntity.ok(ApiResponse.success(productionService.getAllLots(status)));
    }

    @GetMapping("/lots/received")
    @PreAuthorize("hasAuthority('PRODUCTION_READ')")
    @Operation(summary = "Get received lots (RECEPTION or ATTENTE_ABATTAGE status)")
    public ResponseEntity<ApiResponse<List<ProductionLotResponse>>> getReceivedLots() {
        return ResponseEntity.ok(ApiResponse.success(productionService.getReceivedLots()));
    }

    @GetMapping("/lots/{id}")
    @PreAuthorize("hasAuthority('PRODUCTION_READ')")
    @Operation(summary = "Get production lot by ID with full details and history")
    public ResponseEntity<ApiResponse<ProductionLotResponse>> getLotById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(productionService.getLotById(id)));
    }

    @PutMapping("/lots/{id}/status")
    @PreAuthorize("hasAuthority('PRODUCTION_UPDATE')")
    @Operation(summary = "Manually update production lot status (restricted transitions only, e.g. RECEPTION→ATTENTE_ABATTAGE)")
    public ResponseEntity<ApiResponse<ProductionLotResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Statut mis à jour avec succès",
                productionService.updateStatus(id, request.getStatus(), request.getResponsible(), request.getComment())));
    }

    @PostMapping("/lots/sync-from-elevage")
    @PreAuthorize("hasAuthority('PRODUCTION_CREATE')")
    @Operation(summary = "Sync eligible elevage lots (TRANSFERE_PRODUCTION/PRET_ABATTAGE/SLAUGHTERED) to production")
    public ResponseEntity<ApiResponse<List<ProductionLotResponse>>> syncFromElevage() {
        List<ProductionLotResponse> result = productionService.syncFromElevage();
        return new ResponseEntity<>(ApiResponse.success(
                result.size() + " lot(s) importé(s) depuis l'élevage", result), HttpStatus.CREATED);
    }

    // =========================================================
    // Workflow steps (write)
    // =========================================================
    @PostMapping("/slaughter")
    @PreAuthorize("hasAuthority('PRODUCTION_CREATE') and hasAnyRole('ADMIN', 'RESPONSABLE_PRODUCTION', 'RESPONSABLE_ABATTAGE')")
    @Operation(summary = "Record slaughter for a production lot and move to ABATTAGE_TERMINE status")
    public ResponseEntity<ApiResponse<ProductionLotResponse>> createSlaughter(
            @Valid @RequestBody SlaughterCreateRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Abattage enregistré avec succès", productionService.createSlaughter(request)), HttpStatus.CREATED);
    }

    @PostMapping("/cutting")
    @PreAuthorize("hasAuthority('PRODUCTION_CREATE') and hasAnyRole('ADMIN', 'RESPONSABLE_PRODUCTION', 'RESPONSABLE_DECOUPE')")
    @Operation(summary = "Record cutting and update quantities/weights, move to DECOUPE_TERMINEE")
    public ResponseEntity<ApiResponse<ProductionLotResponse>> createCutting(
            @Valid @RequestBody CuttingCreateRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Découpe enregistrée avec succès", productionService.createCutting(request)), HttpStatus.CREATED);
    }

    @PostMapping("/processing")
    @PreAuthorize("hasAuthority('PRODUCTION_CREATE') and hasAnyRole('ADMIN', 'RESPONSABLE_PRODUCTION', 'RESPONSABLE_TRANSFORMATION')")
    @Operation(summary = "Record processing/transformation and move to TRANSFORMATION status")
    public ResponseEntity<ApiResponse<ProductionLotResponse>> createProcessing(
            @Valid @RequestBody ProcessingCreateRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Transformation enregistrée avec succès", productionService.createProcessing(request)), HttpStatus.CREATED);
    }

    @PostMapping("/packaging")
    @PreAuthorize("hasAuthority('PRODUCTION_CREATE') and hasAnyRole('ADMIN', 'RESPONSABLE_PRODUCTION', 'RESPONSABLE_CONDITIONNEMENT')")
    @Operation(summary = "Record packaging, generate production lot number if needed, move to CONTROLE_QUALITE")
    public ResponseEntity<ApiResponse<ProductionLotResponse>> createPackaging(
            @Valid @RequestBody PackagingCreateRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Conditionnement enregistré avec succès", productionService.createPackaging(request)), HttpStatus.CREATED);
    }

    @PostMapping("/quality")
    @PreAuthorize("hasAuthority('PRODUCTION_CREATE') and hasAnyRole('ADMIN', 'RESPONSABLE_PRODUCTION', 'RESPONSABLE_QUALITE')")
    @Operation(summary = "Validate quality check and auto-transfer to stock if conform")
    public ResponseEntity<ApiResponse<ProductionLotResponse>> validateQuality(
            @Valid @RequestBody QualityCheckCreateRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Contrôle qualité enregistré avec succès", productionService.validateQuality(request)), HttpStatus.CREATED);
    }

    @PostMapping("/lots/{id}/transfer-to-stock")
    @PreAuthorize("hasAuthority('PRODUCTION_CREATE') and hasAnyRole('ADMIN', 'RESPONSABLE_PRODUCTION')")
    @Operation(summary = "Manually transfer a valid lot to finished products stock")
    public ResponseEntity<ApiResponse<FinishedProductResponse>> transferToStock(@PathVariable Long id) {
        return new ResponseEntity<>(ApiResponse.success(
                "Transféré en stock avec succès", productionService.transferToStock(id)), HttpStatus.CREATED);
    }

    // =========================================================
    // Finished Products & History
    // =========================================================
    @GetMapping("/finished-products")
    @PreAuthorize("hasAuthority('PRODUCTION_READ')")
    @Operation(summary = "List all finished products in stock or sold")
    public ResponseEntity<ApiResponse<List<FinishedProductResponse>>> getFinishedProducts() {
        return ResponseEntity.ok(ApiResponse.success(productionService.getFinishedProducts()));
    }

    @GetMapping("/history")
    @PreAuthorize("hasAuthority('PRODUCTION_READ')")
    @Operation(summary = "Global timeline of all production events (most recent first)")
    public ResponseEntity<ApiResponse<List<HistoryEventResponse>>> getAllHistory() {
        return ResponseEntity.ok(ApiResponse.success(productionService.getAllHistoryEvents()));
    }
}
