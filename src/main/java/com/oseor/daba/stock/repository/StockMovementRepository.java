package com.oseor.daba.stock.repository;

import com.oseor.daba.stock.entity.StockMovement;
import com.oseor.daba.stock.entity.StockMovementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findByStockId(Long stockId);
    List<StockMovement> findByMovementType(StockMovementType movementType);
    List<StockMovement> findByMovementDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT COALESCE(SUM(m.quantity), 0) FROM StockMovement m WHERE m.movementType = 'ENTREE' AND m.movementDate = :date")
    Integer sumEntriesQuantityByDate(LocalDate date);

    @Query("SELECT COALESCE(SUM(m.quantity), 0) FROM StockMovement m WHERE m.movementType = 'SORTIE' AND m.movementDate = :date")
    Integer sumExitsQuantityByDate(LocalDate date);
}
