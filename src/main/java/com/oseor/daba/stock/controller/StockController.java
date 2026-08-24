package com.oseor.daba.stock.controller;

import com.oseor.daba.common.dto.ApiResponse;
import com.oseor.daba.stock.dto.*;
import com.oseor.daba.stock.service.StockService;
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
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
@Tag(name = "Stock", description = "APIs de gestion des stocks — produits finis, matières premières, mouvements et inventaires")
public class StockController {

    private final StockService stockService;

    // =========================================================
    // Dashboard
    // =========================================================
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Tableau de bord du stock avec KPIs et graphiques")
    public ResponseEntity<ApiResponse<StockDashboardDTO>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getDashboard()));
    }

    // =========================================================
    // Stocks CRUD
    // =========================================================
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Lister tous les stocks de produits finis")
    public ResponseEntity<ApiResponse<List<StockResponse>>> getAllStocks() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getAllStocks()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Obtenir un stock par son identifiant")
    public ResponseEntity<ApiResponse<StockResponse>> getStockById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(stockService.getStockById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Créer une nouvelle entrée de stock")
    public ResponseEntity<ApiResponse<StockResponse>> createStock(
            @Valid @RequestBody StockCreateRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Stock créé avec succès", stockService.createStock(request)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Mettre à jour un stock existant")
    public ResponseEntity<ApiResponse<StockResponse>> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody StockCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Stock mis à jour avec succès", stockService.updateStock(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(summary = "Supprimer un stock")
    public ResponseEntity<ApiResponse<Void>> deleteStock(@PathVariable Long id) {
        stockService.deleteStock(id);
        return ResponseEntity.ok(ApiResponse.success("Stock supprimé avec succès", null));
    }

    // =========================================================
    // Stock Movements
    // =========================================================
    @GetMapping("/movements")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Lister tous les mouvements de stock (entrées et sorties)")
    public ResponseEntity<ApiResponse<List<StockMovementResponse>>> getAllMovements() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getAllMovements()));
    }

    @PostMapping("/in")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Enregistrer une entrée de stock")
    public ResponseEntity<ApiResponse<StockMovementResponse>> stockIn(
            @Valid @RequestBody StockMovementRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Entrée en stock enregistrée avec succès", stockService.stockIn(request)), HttpStatus.CREATED);
    }

    @PostMapping("/out")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Enregistrer une sortie de stock")
    public ResponseEntity<ApiResponse<StockMovementResponse>> stockOut(
            @Valid @RequestBody StockMovementRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Sortie de stock enregistrée avec succès", stockService.stockOut(request)), HttpStatus.CREATED);
    }

    // =========================================================
    // Inventory
    // =========================================================
    @GetMapping("/inventory")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Lister tous les inventaires")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getAllInventories() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getAllInventories()));
    }

    @PostMapping("/inventory")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Créer un nouvel inventaire")
    public ResponseEntity<ApiResponse<InventoryResponse>> createInventory(
            @Valid @RequestBody InventoryCreateRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Inventaire créé avec succès", stockService.createInventory(request)), HttpStatus.CREATED);
    }

    // =========================================================
    // Alerts
    // =========================================================
    @GetMapping("/alerts")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Lister toutes les alertes de stock non résolues")
    public ResponseEntity<ApiResponse<List<StockAlertResponse>>> getAllAlerts() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getAllAlerts()));
    }

    // =========================================================
    // Raw Materials
    // =========================================================
    @GetMapping("/raw-materials")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Lister toutes les matières premières")
    public ResponseEntity<ApiResponse<List<RawMaterialResponse>>> getAllRawMaterials() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getAllRawMaterials()));
    }

    @PostMapping("/raw-materials")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESPONSABLE_STOCK')")
    @Operation(summary = "Créer une nouvelle matière première")
    public ResponseEntity<ApiResponse<RawMaterialResponse>> createRawMaterial(
            @Valid @RequestBody RawMaterialCreateRequest request) {
        return new ResponseEntity<>(ApiResponse.success(
                "Matière première créée avec succès", stockService.createRawMaterial(request)), HttpStatus.CREATED);
    }
}
