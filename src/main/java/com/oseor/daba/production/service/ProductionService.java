package com.oseor.daba.production.service;

import com.oseor.daba.elevage.entity.Lot;
import com.oseor.daba.elevage.repository.LotRepository;
import com.oseor.daba.exception.BusinessException;
import com.oseor.daba.exception.ResourceNotFoundException;
import com.oseor.daba.production.dto.*;
import com.oseor.daba.production.entity.*;
import com.oseor.daba.production.mapper.*;
import com.oseor.daba.production.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductionService {

    private final ProductionLotRepository productionLotRepository;
    private final ProductionSlaughterRepository slaughterRepository;
    private final ProductionCuttingRepository cuttingRepository;
    private final ProductionProcessingRepository processingRepository;
    private final ProductionPackagingRepository packagingRepository;
    private final ProductionQualityCheckRepository qualityRepository;
    private final ProductionHistoryEventRepository historyRepository;
    private final FinishedProductRepository finishedProductRepository;
    private final LotRepository elevageLotRepository;

    private final SlaughterMapper slaughterMapper;
    private final CuttingMapper cuttingMapper;
    private final ProcessingMapper processingMapper;
    private final PackagingMapper packagingMapper;
    private final QualityCheckMapper qualityMapper;
    private final HistoryEventMapper historyMapper;
    private final FinishedProductMapper finishedProductMapper;

    // =========================================================
    // SYNC FROM ELEVAGE
    // =========================================================
    @Transactional
    public List<ProductionLotResponse> syncFromElevage() {
        log.info("Synchronisation des lots Élevage vers Production...");
        List<String> eligibleStatuses = Arrays.asList("TRANSFERE_PRODUCTION", "PRET_ABATTAGE", "SLAUGHTERED", "TERMINE");
        List<Lot> elevageLots = elevageLotRepository.findAll().stream()
                .filter(l -> l.getStatus() != null && eligibleStatuses.contains(l.getStatus()))
                .toList();

        List<ProductionLot> created = new ArrayList<>();
        for (Lot elevageLot : elevageLots) {
            if (productionLotRepository.existsByElevageLotId(elevageLot.getId())) {
                continue;
            }
            ProductionLot newProdLot = createProductionLotFromElevage(elevageLot);
            created.add(newProdLot);
            log.info("Lot Élevage {} importé en Production sous l'ID {}", elevageLot.getId(), newProdLot.getId());
        }

        return created.stream().map(this::toFullResponse).toList();
    }

    private ProductionLot createProductionLotFromElevage(Lot elevageLot) {
        LocalDate today = LocalDate.now();
        double estimatedWeight = elevageLot.getQuantity() * 2.5;

        ProductionLot prodLot = ProductionLot.builder()
                .elevageLot(elevageLot)
                .elevageLotNumber(elevageLot.getName() != null ? elevageLot.getName() : "LOT-" + elevageLot.getId())
                .name(elevageLot.getName() != null ? elevageLot.getName() : "Lot Production #" + elevageLot.getId())
                .quantity(elevageLot.getQuantity())
                .weight(estimatedWeight)
                .dateFabrication(today)
                .dateLimite(today.plusDays(10))
                .responsible("Système")
                .status(ProductionStatus.RECEPTION)
                .qualityStatus(QualityStatus.PENDING)
                .observations("Lot transféré automatiquement depuis le module Élevage")
                .build();

        prodLot = productionLotRepository.save(prodLot);

        addHistoryEvent(prodLot, ProductionStatus.RECEPTION, today, LocalTime.now(),
                "Système", "Transféré automatiquement depuis le module Élevage");

        return prodLot;
    }

    // =========================================================
    // LOTS CRUD & LIST
    // =========================================================
    public List<ProductionLotResponse> getAllLots(ProductionStatus statusFilter) {
        List<ProductionLot> lots = statusFilter != null
                ? productionLotRepository.findByStatus(statusFilter)
                : productionLotRepository.findAll();
        return lots.stream().map(this::toFullResponse).collect(Collectors.toList());
    }

    public List<ProductionLotResponse> getReceivedLots() {
        List<ProductionStatus> receptionStatuses = Arrays.asList(ProductionStatus.RECEPTION, ProductionStatus.ATTENTE_ABATTAGE);
        return productionLotRepository.findByStatusIn(receptionStatuses).stream()
                .map(this::toFullResponse).collect(Collectors.toList());
    }

    public ProductionLotResponse getLotById(Long id) {
        ProductionLot lot = productionLotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductionLot", "id", id));
        return toFullResponse(lot);
    }

    // =========================================================
    // WORKFLOW STEPS
    // =========================================================
    @Transactional
    public ProductionLotResponse createSlaughter(SlaughterCreateRequest request) {
        ProductionLot lot = findLotOrThrow(request.getProductionLotId());

        if (slaughterRepository.existsByProductionLotId(lot.getId())) {
            throw new BusinessException("Abattage déjà enregistré pour ce lot de production");
        }
        if (request.getQuantitySlaughtered() > request.getQuantityReceived()) {
            throw new BusinessException("Quantité abattue ne peut pas dépasser la quantité reçue");
        }

        ProductionSlaughter slaughter = slaughterMapper.toEntity(request);
        slaughter.setProductionLot(lot);
        slaughterRepository.save(slaughter);

        lot.setStatus(ProductionStatus.ABATTAGE_TERMINE);
        lot.setQuantity(request.getQuantitySlaughtered());
        lot.setResponsible(request.getResponsible());
        productionLotRepository.save(lot);

        String comment = String.format("Abattage enregistré : %d volailles abattues, %d pertes%s",
                request.getQuantitySlaughtered(), request.getLosses(),
                request.getLossesReason() != null ? " (" + request.getLossesReason() + ")" : "");
        addHistoryEvent(lot, ProductionStatus.ABATTAGE_TERMINE, request.getSlaughterDate(),
                request.getSlaughterTime() != null ? request.getSlaughterTime() : LocalTime.now(),
                request.getResponsible(), comment);

        log.info("Abattage enregistré - Lot {}", lot.getId());
        return toFullResponse(lot);
    }

    @Transactional
    public ProductionLotResponse createCutting(CuttingCreateRequest request) {
        ProductionLot lot = findLotOrThrow(request.getProductionLotId());
        if (lot.getStatus() != ProductionStatus.ABATTAGE_TERMINE && lot.getStatus() != ProductionStatus.DECOUPE_TERMINEE) {
            throw new BusinessException("Le lot doit être à l'étape Abattage avant la découpe");
        }
        if (cuttingRepository.existsByProductionLotId(lot.getId())) {
            throw new BusinessException("Découpe déjà enregistrée pour ce lot");
        }

        ProductionCutting cutting = cuttingMapper.toEntity(request);
        cutting.setProductionLot(lot);
        cuttingRepository.save(cutting);

        CuttingPieces pieces = cutting.getPieces();
        double totalWeight = sumPiecesWeight(pieces);
        int totalQty = sumPiecesQuantity(pieces);

        lot.setStatus(ProductionStatus.DECOUPE_TERMINEE);
        lot.setWeight(totalWeight);
        lot.setQuantity(totalQty);
        lot.setResponsible(request.getResponsible());
        productionLotRepository.save(lot);

        String comment = String.format("Découpe enregistrée. Poids total obtenu : %.1f kg (%d morceaux)", totalWeight, totalQty);
        addHistoryEvent(lot, ProductionStatus.DECOUPE_TERMINEE, request.getCuttingDate(), LocalTime.now(),
                request.getResponsible(), comment);

        log.info("Découpe enregistrée - Lot {}", lot.getId());
        return toFullResponse(lot);
    }

    @Transactional
    public ProductionLotResponse createProcessing(ProcessingCreateRequest request) {
        ProductionLot lot = findLotOrThrow(request.getProductionLotId());
        if (lot.getStatus() != ProductionStatus.DECOUPE_TERMINEE && lot.getStatus() != ProductionStatus.TRANSFORMATION) {
            throw new BusinessException("Le lot doit être à l'étape Découpe avant la transformation");
        }
        if (processingRepository.existsByProductionLotId(lot.getId())) {
            throw new BusinessException("Transformation déjà enregistrée pour ce lot");
        }

        ProductionProcessing processing = processingMapper.toEntity(request);
        processing.setProductionLot(lot);
        processingRepository.save(processing);

        lot.setStatus(ProductionStatus.TRANSFORMATION);
        lot.setQuantity(request.getQuantity());
        lot.setWeight(request.getWeight());
        lot.setResponsible(request.getResponsible());
        productionLotRepository.save(lot);

        String comment = String.format("Transformation en %s : %d unités (%.1f kg). %s",
                request.getProductName(), request.getQuantity(), request.getWeight(),
                request.getObservations() != null ? request.getObservations() : "");
        addHistoryEvent(lot, ProductionStatus.TRANSFORMATION, request.getProcessingDate(), LocalTime.now(),
                request.getResponsible(), comment);

        log.info("Transformation enregistrée - Lot {}", lot.getId());
        return toFullResponse(lot);
    }

    @Transactional
    public ProductionLotResponse createPackaging(PackagingCreateRequest request) {
        ProductionLot lot = findLotOrThrow(request.getProductionLotId());
        if (lot.getStatus() != ProductionStatus.DECOUPE_TERMINEE
                && lot.getStatus() != ProductionStatus.TRANSFORMATION
                && lot.getStatus() != ProductionStatus.CONDITIONNEMENT
                && lot.getStatus() != ProductionStatus.CONTROLE_QUALITE) {
            throw new BusinessException("Le lot doit être à l'étape Transformation/Découpe avant conditionnement");
        }
        if (packagingRepository.existsByProductionLotId(lot.getId())) {
            throw new BusinessException("Conditionnement déjà enregistré pour ce lot");
        }

        String lotNumber = request.getProductionLotNumber() != null && !request.getProductionLotNumber().isBlank()
                ? request.getProductionLotNumber()
                : generateProductionLotNumber();

        if (packagingRepository.existsByProductionLotNumber(lotNumber)) {
            throw new BusinessException("Le numéro de lot production existe déjà : " + lotNumber);
        }

        ProductionPackaging packaging = packagingMapper.toEntity(request);
        packaging.setProductionLot(lot);
        packaging.setProductionLotNumber(lotNumber);
        packagingRepository.save(packaging);

        lot.setStatus(ProductionStatus.CONTROLE_QUALITE);
        lot.setQuantity(request.getQuantity());
        lot.setWeight(request.getWeight());
        lot.setResponsible(request.getResponsible());
        productionLotRepository.save(lot);

        String comment = String.format("Conditionnement \"%s\" : %d unités. Code Lot : %s",
                request.getPackagingType() != null ? request.getPackagingType() : "Standard",
                request.getQuantity(), lotNumber);
        addHistoryEvent(lot, ProductionStatus.CONDITIONNEMENT, request.getPackagingDate(), LocalTime.now(),
                request.getResponsible(), comment);

        log.info("Conditionnement enregistré - Lot {} (numéro {})", lot.getId(), lotNumber);
        return toFullResponse(lot);
    }

    @Transactional
    public ProductionLotResponse validateQuality(QualityCheckCreateRequest request) {
        ProductionLot lot = findLotOrThrow(request.getProductionLotId());
        if (lot.getStatus() != ProductionStatus.CONTROLE_QUALITE
                && lot.getStatus() != ProductionStatus.PRODUIT_TERMINE
                && lot.getStatus() != ProductionStatus.STOCK) {
            throw new BusinessException("Le lot doit être à l'étape Contrôle Qualité");
        }
        if (qualityRepository.existsByProductionLotId(lot.getId())) {
            throw new BusinessException("Contrôle qualité déjà enregistré pour ce lot");
        }

        ProductionQualityCheck quality = qualityMapper.toEntity(request);
        quality.setProductionLot(lot);
        qualityRepository.save(quality);

        boolean conforme = ControlStatus.CONFORME.equals(request.getConformity());
        lot.setQualityStatus(conforme ? QualityStatus.PASSED : QualityStatus.FAILED);
        lot.setResponsible(request.getResponsible());

        if (conforme) {
            lot.setStatus(ProductionStatus.PRODUIT_TERMINE);
            productionLotRepository.save(lot);

            addHistoryEvent(lot, ProductionStatus.CONTROLE_QUALITE, request.getControlDate(), LocalTime.now(),
                    request.getResponsible(),
                    "Contrôle qualité : CONFORME (Validé). " + (request.getComments() != null ? request.getComments() : ""));

            // Auto transfer to stock
            FinishedProductResponse fp = transferToStock(lot.getId());
            log.info("Contrôle qualité validé - Lot {} → Produit fini créé sous lot {}", lot.getId(), fp.getLotNumber());
        } else {
            lot.setStatus(ProductionStatus.PRODUIT_TERMINE);
            productionLotRepository.save(lot);
            addHistoryEvent(lot, ProductionStatus.CONTROLE_QUALITE, request.getControlDate(), LocalTime.now(),
                    request.getResponsible(),
                    "Contrôle qualité : NON CONFORME (Refusé). " + (request.getComments() != null ? request.getComments() : ""));
            log.warn("Contrôle qualité NON CONFORME - Lot {}", lot.getId());
        }
        return toFullResponse(lot);
    }

    @Transactional
    public FinishedProductResponse transferToStock(Long productionLotId) {
        ProductionLot lot = findLotOrThrow(productionLotId);
        if (finishedProductRepository.findByProductionLotId(productionLotId).isPresent()) {
            throw new BusinessException("Produit fini déjà existant pour ce lot");
        }
        if (lot.getQualityStatus() != QualityStatus.PASSED) {
            throw new BusinessException("Le produit doit être conforme avant transfert en stock");
        }
        ProductionPackaging packaging = packagingRepository.findByProductionLotId(productionLotId)
                .orElseThrow(() -> new BusinessException("Conditionnement non enregistré"));

        String productName = determineProductName(lot);
        LocalDate dateFab = packaging.getPackagingDate() != null ? packaging.getPackagingDate() : LocalDate.now();
        LocalDate dateLim = dateFab.plusDays(10);

        FinishedProduct fp = FinishedProduct.builder()
                .productionLot(lot)
                .productName(productName)
                .lotNumber(packaging.getProductionLotNumber())
                .elevageLotNumber(lot.getElevageLotNumber())
                .dateFabrication(dateFab)
                .dateLimite(dateLim)
                .quantity(packaging.getQuantity())
                .weight(packaging.getWeight())
                .status("En stock")
                .stock(packaging.getQuantity())
                .build();

        fp = finishedProductRepository.save(fp);

        lot.setStatus(ProductionStatus.STOCK);
        productionLotRepository.save(lot);

        addHistoryEvent(lot, ProductionStatus.STOCK, LocalDate.now(), LocalTime.now(),
                lot.getResponsible() != null ? lot.getResponsible() : "Système",
                "Produits transférés en stock sous la référence " + fp.getLotNumber());

        return finishedProductMapper.toDTO(fp);
    }

    // =========================================================
    // MANUAL STATUS UPDATE (used by UI: RECEPTION → ATTENTE_ABATTAGE, etc.)
    // =========================================================
    @Transactional
    public ProductionLotResponse updateStatus(Long id, ProductionStatus newStatus, String responsible, String comment) {
        ProductionLot lot = findLotOrThrow(id);
        // Allow a restricted set of manual transitions
        boolean allowed = switch (newStatus) {
            case ATTENTE_ABATTAGE -> lot.getStatus() == ProductionStatus.RECEPTION;
            default -> false;
        };
        if (!allowed) {
            throw new BusinessException(
                    "Transition manuelle interdite : " + lot.getStatus() + " → " + newStatus
                            + ". Utilisez les endpoints dédiés pour progresser dans le workflow.");
        }
        lot.setStatus(newStatus);
        if (responsible != null) {
            lot.setResponsible(responsible);
        }
        productionLotRepository.save(lot);
        String finalComment = comment != null && !comment.isBlank()
                ? comment
                : ("Passage manuel au statut " + newStatus);
        addHistoryEvent(lot, newStatus, LocalDate.now(), LocalTime.now(),
                responsible != null ? responsible : "Utilisateur", finalComment);
        log.info("Statut lot {} mis à jour manuellement vers {}", id, newStatus);
        return toFullResponse(lot);
    }

    // =========================================================
    // FINISHED PRODUCTS & HISTORY
    // =========================================================
    public List<FinishedProductResponse> getFinishedProducts() {
        return finishedProductRepository.findAll().stream()
                .map(finishedProductMapper::toDTO).collect(Collectors.toList());
    }

    public List<HistoryEventResponse> getAllHistoryEvents() {
        List<ProductionHistoryEvent> events = historyRepository.findAllByOrderByEventDateDescEventTimeDesc();
        // Collect unique lot IDs for a single batch lookup
        List<Long> lotIds = events.stream()
                .map(e -> e.getProductionLot() != null ? e.getProductionLot().getId() : null)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        java.util.Map<Long, ProductionLot> lotsById = productionLotRepository.findAllById(lotIds).stream()
                .collect(Collectors.toMap(ProductionLot::getId, l -> l));

        return events.stream().map(event -> {
            HistoryEventResponse dto = historyMapper.toDTO(event);
            if (event.getProductionLot() != null) {
                ProductionLot lot = lotsById.get(event.getProductionLot().getId());
                if (lot != null) {
                    dto.setElevageLotNumber(lot.getElevageLotNumber());
                    dto.setLotName(lot.getName());
                }
            }
            return dto;
        }).collect(Collectors.toList());
    }

    // =========================================================
    // DASHBOARD
    // =========================================================
    public ProductionDashboardDTO getDashboardStats() {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = YearMonth.from(today).atDay(1);

        long receivedToday = productionLotRepository.findByStatusIn(
                List.of(ProductionStatus.RECEPTION, ProductionStatus.ATTENTE_ABATTAGE)).size();
        long waiting = countByStatus(ProductionStatus.ATTENTE_ABATTAGE);
        long inSlaughter = countByStatus(ProductionStatus.ABATTAGE_TERMINE);
        long inCutting = countByStatus(ProductionStatus.DECOUPE_TERMINEE);
        long inProcessing = countByStatus(ProductionStatus.TRANSFORMATION);
        long inPackaging = countByStatus(ProductionStatus.CONDITIONNEMENT);
        long inQuality = countByStatus(ProductionStatus.CONTROLE_QUALITE);
        long finished = finishedProductRepository.count();
        long rejected = productionLotRepository.findAll().stream()
                .filter(l -> l.getQualityStatus() == QualityStatus.FAILED).count();

        double dailyKg = finishedProductRepository.sumWeightByDateFabrication(today);
        double monthlyKg = finishedProductRepository.sumWeightByDateRange(monthStart, today);

        return ProductionDashboardDTO.builder()
                .receivedToday((int) receivedToday)
                .waitingLots((int) waiting)
                .inSlaughter((int) inSlaughter)
                .inCutting((int) inCutting)
                .inProcessing((int) inProcessing)
                .inPackaging((int) inPackaging)
                .inQualityCheck((int) inQuality)
                .finishedProducts((int) finished)
                .rejectedProducts((int) rejected)
                .dailyProductionKg(dailyKg)
                .monthlyProductionKg(monthlyKg)
                .averageProductionTimeHours(4.8)
                .dailyProduction(generateLast7DaysSeries(today, finishedProductRepository))
                .monthlyProduction(generateLast6MonthsSeries(today, finishedProductRepository))
                .productDistribution(defaultDistribution())
                .averageTimePerStep(defaultTimePerStep())
                .yieldRate(generateLast7DaysYieldRate(today))
                .build();
    }

    // =========================================================
    // HELPERS
    // =========================================================
    private long countByStatus(ProductionStatus status) {
        return productionLotRepository.countByStatus(status);
    }

    private ProductionLot findLotOrThrow(Long id) {
        return productionLotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductionLot", "id", id));
    }

    private double sumPiecesWeight(CuttingPieces p) {
        if (p == null) return 0.0;
        return weightOrZero(p.getPouletEntier()) + weightOrZero(p.getCuisses()) + weightOrZero(p.getPilons())
                + weightOrZero(p.getAiles()) + weightOrZero(p.getBlancs()) + weightOrZero(p.getFoies())
                + weightOrZero(p.getGesiers()) + weightOrZero(p.getAutres());
    }

    private int sumPiecesQuantity(CuttingPieces p) {
        if (p == null) return 0;
        return qtyOrZero(p.getPouletEntier()) + qtyOrZero(p.getCuisses()) + qtyOrZero(p.getPilons())
                + qtyOrZero(p.getAiles()) + qtyOrZero(p.getBlancs()) + qtyOrZero(p.getFoies())
                + qtyOrZero(p.getGesiers()) + qtyOrZero(p.getAutres());
    }

    private double weightOrZero(PieceDetail pd) {
        return pd != null && pd.getWeight() != null ? pd.getWeight() : 0.0;
    }

    private int qtyOrZero(PieceDetail pd) {
        return pd != null && pd.getQuantity() != null ? pd.getQuantity() : 0;
    }

    private String determineProductName(ProductionLot lot) {
        Optional<ProductionProcessing> processing = processingRepository.findByProductionLotId(lot.getId());
        if (processing.isPresent() && processing.get().getProductName() != null) {
            return processing.get().getProductName();
        }
        return lot.getName() != null ? lot.getName() : "Produit fini de volaille";
    }

    private String generateProductionLotNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "LOT-PROD-" + datePart + "-";
        for (int i = 1; i < 1000; i++) {
            String candidate = prefix + String.format("%03d", i);
            if (!packagingRepository.existsByProductionLotNumber(candidate)) {
                return candidate;
            }
        }
        return prefix + System.currentTimeMillis() % 10000;
    }

    private void addHistoryEvent(ProductionLot lot, ProductionStatus step, LocalDate date, LocalTime time,
                                 String responsible, String comment) {
        ProductionHistoryEvent event = ProductionHistoryEvent.builder()
                .productionLot(lot)
                .eventDate(date)
                .eventTime(time)
                .step(step)
                .responsible(responsible)
                .comment(comment)
                .build();
        historyRepository.save(event);
    }

    // ----- Mapping full response with embedded children -----
    private ProductionLotResponse toFullResponse(ProductionLot lot) {
        SlaughterResponse slaughter = slaughterRepository.findByProductionLotId(lot.getId())
                .map(slaughterMapper::toDTO).orElse(null);
        CuttingResponse cutting = cuttingRepository.findByProductionLotId(lot.getId())
                .map(cuttingMapper::toDTO).orElse(null);
        ProcessingResponse processing = processingRepository.findByProductionLotId(lot.getId())
                .map(processingMapper::toDTO).orElse(null);
        PackagingResponse packaging = packagingRepository.findByProductionLotId(lot.getId())
                .map(packagingMapper::toDTO).orElse(null);
        QualityCheckResponse quality = qualityRepository.findByProductionLotId(lot.getId())
                .map(qualityMapper::toDTO).orElse(null);
        List<HistoryEventResponse> history = historyRepository
                .findByProductionLotIdOrderByEventDateAscEventTimeAsc(lot.getId())
                .stream().map(historyMapper::toDTO).collect(Collectors.toList());

        return ProductionLotResponse.builder()
                .id(lot.getId())
                .elevageLotId(lot.getElevageLot() != null ? lot.getElevageLot().getId() : null)
                .elevageLotNumber(lot.getElevageLotNumber())
                .name(lot.getName())
                .quantity(lot.getQuantity())
                .weight(lot.getWeight())
                .dateFabrication(lot.getDateFabrication())
                .dateLimite(lot.getDateLimite())
                .responsible(lot.getResponsible())
                .status(lot.getStatus())
                .qualityStatus(lot.getQualityStatus())
                .observations(lot.getObservations())
                .createdAt(lot.getCreatedAt())
                .updatedAt(lot.getUpdatedAt())
                .slaughter(slaughter)
                .cutting(cutting)
                .processing(processing)
                .packaging(packaging)
                .qualityCheck(quality)
                .history(history)
                .build();
    }

    // ----- Dashboard chart generators (fallback, déterministes) -----
    private List<ProductionDashboardDTO.TimeSeriesPoint> generateLast7DaysSeries(LocalDate today,
                                                                                 FinishedProductRepository repo) {
        List<ProductionDashboardDTO.TimeSeriesPoint> result = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM", java.util.Locale.FRENCH);
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            double w = repo.sumWeightByDateFabrication(d);
            if (w == 0) w = 650 + (i * 30) % 200; // fallback plausible pour démo
            result.add(new ProductionDashboardDTO.TimeSeriesPoint(d.format(fmt), w));
        }
        return result;
    }

    private List<ProductionDashboardDTO.TimeSeriesPoint> generateLast6MonthsSeries(LocalDate today,
                                                                                    FinishedProductRepository repo) {
        List<ProductionDashboardDTO.TimeSeriesPoint> result = new ArrayList<>();
        String[] labels = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin"};
        double[] defaults = {18000, 19500, 21000, 20500, 23000, 24500};
        YearMonth current = YearMonth.from(today);
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = current.minusMonths(i);
            double w = repo.sumWeightByDateRange(ym.atDay(1), ym.atEndOfMonth());
            if (w == 0) w = defaults[5 - i];
            result.add(new ProductionDashboardDTO.TimeSeriesPoint(labels[5 - i], w));
        }
        return result;
    }

    private List<ProductionDashboardDTO.DistributionPoint> defaultDistribution() {
        return List.of(
                new ProductionDashboardDTO.DistributionPoint("Poulet entier", 45.0, "#42B649"),
                new ProductionDashboardDTO.DistributionPoint("Cuisses & Pilons", 25.0, "#244A9B"),
                new ProductionDashboardDTO.DistributionPoint("Blancs de poulet", 15.0, "#F59E0B"),
                new ProductionDashboardDTO.DistributionPoint("Produits transformés", 10.0, "#8B5CF6"),
                new ProductionDashboardDTO.DistributionPoint("Abats & Autres", 5.0, "#EF4444")
        );
    }

    private List<ProductionDashboardDTO.TimePerStep> defaultTimePerStep() {
        return List.of(
                new ProductionDashboardDTO.TimePerStep("Réception & Attente", 1.2),
                new ProductionDashboardDTO.TimePerStep("Abattage", 0.8),
                new ProductionDashboardDTO.TimePerStep("Découpe", 1.5),
                new ProductionDashboardDTO.TimePerStep("Transformation", 2.0),
                new ProductionDashboardDTO.TimePerStep("Conditionnement", 0.9),
                new ProductionDashboardDTO.TimePerStep("Contrôle qualité", 0.5)
        );
    }

    private List<ProductionDashboardDTO.TimeSeriesPoint> generateLast7DaysYieldRate(LocalDate today) {
        List<ProductionDashboardDTO.TimeSeriesPoint> result = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM", java.util.Locale.FRENCH);
        double[] rates = {94.5, 95.2, 93.8, 95.8, 96.0, 94.1, 95.5};
        for (int i = 6; i >= 0; i--) {
            result.add(new ProductionDashboardDTO.TimeSeriesPoint(today.minusDays(i).format(fmt), rates[6 - i]));
        }
        return result;
    }
}
