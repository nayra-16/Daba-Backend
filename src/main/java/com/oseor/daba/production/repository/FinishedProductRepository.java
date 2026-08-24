package com.oseor.daba.production.repository;

import com.oseor.daba.production.entity.FinishedProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface FinishedProductRepository extends JpaRepository<FinishedProduct, Long> {
    Optional<FinishedProduct> findByLotNumber(String lotNumber);
    boolean existsByLotNumber(String lotNumber);
    Optional<FinishedProduct> findByProductionLotId(Long productionLotId);

    @Query("SELECT COALESCE(SUM(fp.weight), 0) FROM FinishedProduct fp WHERE fp.dateFabrication = :date")
    double sumWeightByDateFabrication(LocalDate date);

    @Query("SELECT COALESCE(SUM(fp.weight), 0) FROM FinishedProduct fp WHERE fp.dateFabrication BETWEEN :start AND :end")
    double sumWeightByDateRange(LocalDate start, LocalDate end);
}
