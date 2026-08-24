package com.oseor.daba.production.repository;

import com.oseor.daba.production.entity.ProductionLot;
import com.oseor.daba.production.entity.ProductionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductionLotRepository extends JpaRepository<ProductionLot, Long> {
    List<ProductionLot> findByStatus(ProductionStatus status);

    List<ProductionLot> findByStatusIn(List<ProductionStatus> statuses);

    Optional<ProductionLot> findByElevageLotId(Long elevageLotId);

    boolean existsByElevageLotId(Long elevageLotId);

    @Query("SELECT COUNT(p) FROM ProductionLot p WHERE p.dateFabrication = :date")
    long countByDateFabrication(LocalDate date);

    @Query("SELECT COUNT(p) FROM ProductionLot p WHERE p.status = :status")
    long countByStatus(ProductionStatus status);
}
