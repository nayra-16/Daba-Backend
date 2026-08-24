package com.oseor.daba.stock.repository;

import com.oseor.daba.stock.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    Optional<Stock> findByLotNumber(String lotNumber);
    boolean existsByLotNumber(String lotNumber);
    List<Stock> findByCategory(String category);
    List<Stock> findByFinishedProductId(Long finishedProductId);

    @Query("SELECT s FROM Stock s WHERE s.quantityAvailable <= s.quantityMinimum")
    List<Stock> findLowStockItems();

    @Query("SELECT COALESCE(SUM(s.quantityAvailable), 0) FROM Stock s")
    Integer sumTotalQuantityAvailable();

    @Query("SELECT COALESCE(SUM(s.weightKg), 0) FROM Stock s")
    Double sumTotalWeightKg();
}
