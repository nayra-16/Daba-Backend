package com.oseor.daba.stock.service;

import com.oseor.daba.exception.ResourceNotFoundException;
import com.oseor.daba.production.entity.FinishedProduct;
import com.oseor.daba.production.repository.FinishedProductRepository;
import com.oseor.daba.stock.dto.*;
import com.oseor.daba.stock.entity.*;
import com.oseor.daba.stock.exception.InsufficientStockException;
import com.oseor.daba.stock.exception.StockNotFoundException;
import com.oseor.daba.stock.mapper.*;
import com.oseor.daba.stock.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final InventoryRepository inventoryRepository;
    private final StockAlertRepository stockAlertRepository;
    private final FinishedProductRepository finishedProductRepository;

    private final StockMapper stockMapper;
    private final StockMovementMapper stockMovementMapper;
    private final RawMaterialMapper rawMaterialMapper;
    private final InventoryMapper inventoryMapper;
    private final StockAlertMapper stockAlertMapper;

    // =========================================================
    // DASHBOARD
    // =========================================================
    public StockDashboardDTO getDashboard() {
        log.info("Calcul du dashboard Stock...");

        long totalFinishedProducts = stockRepository.count();
        long totalRawMaterials = rawMaterialRepository.count();
        long lowStockCount = stockRepository.findLowStockItems().size()
                + rawMaterialRepository.findLowStockMaterials().size();
        long criticalAlerts = stockAlertRepository.countByAlertLevelAndResolvedFalse(StockAlertLevel.CRITIQUE);
        long totalAlerts = stockAlertRepository.countByResolvedFalse();

        LocalDate today = LocalDate.now();
        Integer todayEntries = stockMovementRepository.sumEntriesQuantityByDate(today);
        Integer todayExits = stockMovementRepository.sumExitsQuantityByDate(today);
        Double totalWeightKg = stockRepository.sumTotalWeightKg();

        // Category distribution
        List<StockDashboardDTO.CategoryDistribution> distribution = buildCategoryDistribution();

        // Weekly movements
        List<StockDashboardDTO.TimeSeriesPoint> weeklyMovements = buildWeeklyMovements();

        // Top products
        List<StockDashboardDTO.TopProduct> topProducts = stockRepository.findAll().stream()
                .sorted((a, b) -> b.getQuantityAvailable().compareTo(a.getQuantityAvailable()))
                .limit(5)
                .map(s -> StockDashboardDTO.TopProduct.builder()
                        .productName(s.getProductName())
                        .quantity(s.getQuantityAvailable())
                        .status(s.getQuantityAvailable() > s.getQuantityMinimum() ? "Normal" : "Faible")
                        .build())
                .collect(Collectors.toList());

        // Recent alerts
        List<StockDashboardDTO.AlertSummary> recentAlerts = stockAlertRepository.findByResolvedFalse().stream()
                .limit(5)
                .map(a -> StockDashboardDTO.AlertSummary.builder()
                        .message(a.getMessage())
                        .level(a.getAlertLevel().name())
                        .alertType(a.getAlertType())
                        .build())
                .collect(Collectors.toList());

        return StockDashboardDTO.builder()
                .totalFinishedProducts((int) totalFinishedProducts)
                .totalRawMaterials((int) totalRawMaterials)
                .lowStockCount((int) lowStockCount)
                .criticalAlertCount((int) criticalAlerts)
                .totalAlerts((int) totalAlerts)
                .totalStockValueEur(0.0)
                .todayEntries(todayEntries != null ? todayEntries : 0)
                .todayExits(todayExits != null ? todayExits : 0)
                .totalWeightKg(totalWeightKg != null ? totalWeightKg : 0.0)
                .categoryDistribution(distribution)
                .weeklyMovements(weeklyMovements)
                .topProducts(topProducts)
                .recentAlerts(recentAlerts)
                .build();
    }

    private List<StockDashboardDTO.CategoryDistribution> buildCategoryDistribution() {
        List<Stock> stocks = stockRepository.findAll();
        return stocks.stream()
                .collect(Collectors.groupingBy(Stock::getCategory, Collectors.summingInt(Stock::getQuantityAvailable)))
                .entrySet().stream()
                .map(e -> StockDashboardDTO.CategoryDistribution.builder()
                        .name(e.getKey())
                        .value(e.getValue())
                        .color("#42B649")
                        .build())
                .collect(Collectors.toList());
    }

    private List<StockDashboardDTO.TimeSeriesPoint> buildWeeklyMovements() {
        LocalDate today = LocalDate.now();
        return java.util.stream.IntStream.range(0, 7)
                .mapToObj(i -> {
                    LocalDate date = today.minusDays(6 - i);
                    Integer entries = stockMovementRepository.sumEntriesQuantityByDate(date);
                    Integer exits = stockMovementRepository.sumExitsQuantityByDate(date);
                    return StockDashboardDTO.TimeSeriesPoint.builder()
                            .date(date.toString())
                            .entrees(entries != null ? entries.doubleValue() : 0.0)
                            .sorties(exits != null ? exits.doubleValue() : 0.0)
                            .build();
                })
                .collect(Collectors.toList());
    }

    // =========================================================
    // STOCKS CRUD
    // =========================================================
    public List<StockResponse> getAllStocks() {
        return stockRepository.findAll().stream()
                .map(stockMapper::toDTO)
                .collect(Collectors.toList());
    }

    public StockResponse getStockById(Long id) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new StockNotFoundException("Stock", "id", id));
        return stockMapper.toDTO(stock);
    }

    @Transactional
    public StockResponse createStock(StockCreateRequest request) {
        log.info("Création d'un nouveau stock: {}", request.getProductName());
        Stock stock = stockMapper.toEntity(request);

        if (request.getFinishedProductId() != null) {
            FinishedProduct fp = finishedProductRepository.findById(request.getFinishedProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("FinishedProduct", "id", request.getFinishedProductId()));
            stock.setFinishedProduct(fp);
        }

        if (stock.getDateEntree() == null) {
            stock.setDateEntree(LocalDate.now());
        }
        if (stock.getQuantityReserved() == null) {
            stock.setQuantityReserved(0);
        }

        Stock saved = stockRepository.save(stock);
        checkAndCreateAlerts(saved);
        return stockMapper.toDTO(saved);
    }

    @Transactional
    public StockResponse updateStock(Long id, StockCreateRequest request) {
        log.info("Mise à jour du stock ID: {}", id);
        Stock existing = stockRepository.findById(id)
                .orElseThrow(() -> new StockNotFoundException("Stock", "id", id));

        existing.setProductName(request.getProductName());
        existing.setCategory(request.getCategory());
        existing.setQuantityAvailable(request.getQuantityAvailable());
        existing.setQuantityMinimum(request.getQuantityMinimum());
        if (request.getQuantityReserved() != null) {
            existing.setQuantityReserved(request.getQuantityReserved());
        }
        existing.setWeightKg(request.getWeightKg());
        existing.setUnit(request.getUnit());
        existing.setUnitPrice(request.getUnitPrice());
        existing.setDatePeremption(request.getDatePeremption());
        existing.setLocation(request.getLocation());
        existing.setObservations(request.getObservations());

        Stock saved = stockRepository.save(existing);
        checkAndCreateAlerts(saved);
        return stockMapper.toDTO(saved);
    }

    @Transactional
    public void deleteStock(Long id) {
        log.info("Suppression du stock ID: {}", id);
        if (!stockRepository.existsById(id)) {
            throw new StockNotFoundException("Stock", "id", id);
        }
        stockRepository.deleteById(id);
    }

    // =========================================================
    // MOVEMENTS
    // =========================================================
    public List<StockMovementResponse> getAllMovements() {
        return stockMovementRepository.findAll().stream()
                .map(stockMovementMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public StockMovementResponse stockIn(StockMovementRequest request) {
        log.info("Entrée stock - stockId: {}, quantité: {}", request.getStockId(), request.getQuantity());
        Stock stock = stockRepository.findById(request.getStockId())
                .orElseThrow(() -> new StockNotFoundException("Stock", "id", request.getStockId()));

        request.setMovementType(StockMovementType.ENTREE);
        StockMovement movement = buildMovement(stock, request);
        StockMovement saved = stockMovementRepository.save(movement);

        stock.setQuantityAvailable(stock.getQuantityAvailable() + request.getQuantity());
        if (request.getWeightKg() != null && stock.getWeightKg() != null) {
            stock.setWeightKg(stock.getWeightKg() + request.getWeightKg());
        }
        stockRepository.save(stock);

        return stockMovementMapper.toDTO(saved);
    }

    @Transactional
    public StockMovementResponse stockOut(StockMovementRequest request) {
        log.info("Sortie stock - stockId: {}, quantité: {}", request.getStockId(), request.getQuantity());
        Stock stock = stockRepository.findById(request.getStockId())
                .orElseThrow(() -> new StockNotFoundException("Stock", "id", request.getStockId()));

        if (stock.getQuantityAvailable() < request.getQuantity()) {
            throw new InsufficientStockException(stock.getProductName(), request.getQuantity(), stock.getQuantityAvailable());
        }

        request.setMovementType(StockMovementType.SORTIE);
        StockMovement movement = buildMovement(stock, request);
        StockMovement saved = stockMovementRepository.save(movement);

        stock.setQuantityAvailable(stock.getQuantityAvailable() - request.getQuantity());
        if (request.getWeightKg() != null && stock.getWeightKg() != null) {
            stock.setWeightKg(Math.max(0, stock.getWeightKg() - request.getWeightKg()));
        }
        stockRepository.save(stock);
        checkAndCreateAlerts(stock);

        return stockMovementMapper.toDTO(saved);
    }

    private StockMovement buildMovement(Stock stock, StockMovementRequest request) {
        return StockMovement.builder()
                .stock(stock)
                .movementType(request.getMovementType())
                .quantity(request.getQuantity())
                .weightKg(request.getWeightKg())
                .movementDate(request.getMovementDate() != null ? request.getMovementDate() : LocalDate.now())
                .movementTime(request.getMovementTime() != null ? request.getMovementTime() : LocalTime.now())
                .reference(request.getReference())
                .reason(request.getReason())
                .responsible(request.getResponsible())
                .observations(request.getObservations())
                .build();
    }

    // =========================================================
    // INVENTORY
    // =========================================================
    public List<InventoryResponse> getAllInventories() {
        return inventoryRepository.findAll().stream()
                .map(inventoryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public InventoryResponse createInventory(InventoryCreateRequest request) {
        log.info("Création d'un inventaire pour le stock ID: {}", request.getStockId());
        Stock stock = stockRepository.findById(request.getStockId())
                .orElseThrow(() -> new StockNotFoundException("Stock", "id", request.getStockId()));

        int gap = request.getActualQuantity() - request.getTheoreticalQuantity();
        String status = gap == 0 ? "CONFORME" : (gap > 0 ? "EXCEDENT" : "DEFICIT");

        Inventory inventory = Inventory.builder()
                .stock(stock)
                .inventoryDate(request.getInventoryDate())
                .theoreticalQuantity(request.getTheoreticalQuantity())
                .actualQuantity(request.getActualQuantity())
                .gap(gap)
                .responsible(request.getResponsible())
                .status(status)
                .observations(request.getObservations())
                .build();

        return inventoryMapper.toDTO(inventoryRepository.save(inventory));
    }

    // =========================================================
    // ALERTS
    // =========================================================
    public List<StockAlertResponse> getAllAlerts() {
        return stockAlertRepository.findByResolvedFalse().stream()
                .map(stockAlertMapper::toDTO)
                .collect(Collectors.toList());
    }

    private void checkAndCreateAlerts(Stock stock) {
        if (stock.getQuantityAvailable() <= stock.getQuantityMinimum()) {
            StockAlertLevel level = stock.getQuantityAvailable() == 0
                    ? StockAlertLevel.CRITIQUE : StockAlertLevel.FAIBLE;

            boolean alreadyExists = stockAlertRepository.findByStockId(stock.getId()).stream()
                    .anyMatch(a -> !a.isResolved());
            if (!alreadyExists) {
                StockAlert alert = StockAlert.builder()
                        .stock(stock)
                        .alertType("STOCK_BAS")
                        .alertLevel(level)
                        .message(String.format("Stock bas pour '%s' : %d %s disponibles (minimum: %d)",
                                stock.getProductName(), stock.getQuantityAvailable(),
                                stock.getUnit(), stock.getQuantityMinimum()))
                        .thresholdValue(stock.getQuantityMinimum().doubleValue())
                        .currentValue(stock.getQuantityAvailable().doubleValue())
                        .alertDate(LocalDate.now())
                        .resolved(false)
                        .build();
                stockAlertRepository.save(alert);
                log.info("Alerte créée pour le stock: {}", stock.getProductName());
            }
        }
    }

    // =========================================================
    // RAW MATERIALS
    // =========================================================
    public List<RawMaterialResponse> getAllRawMaterials() {
        return rawMaterialRepository.findAll().stream()
                .map(rawMaterialMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public RawMaterialResponse createRawMaterial(RawMaterialCreateRequest request) {
        log.info("Création d'une matière première: {}", request.getName());
        if (request.getReference() != null && rawMaterialRepository.existsByReference(request.getReference())) {
            throw new com.oseor.daba.exception.BusinessException(
                    "Une matière première avec la référence '" + request.getReference() + "' existe déjà.");
        }
        RawMaterial material = rawMaterialMapper.toEntity(request);
        return rawMaterialMapper.toDTO(rawMaterialRepository.save(material));
    }
}
