package com.oseor.daba.stock.repository;

import com.oseor.daba.stock.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    List<Inventory> findByStockId(Long stockId);
    List<Inventory> findByInventoryDateBetween(LocalDate start, LocalDate end);
    List<Inventory> findByStatus(String status);
    boolean existsByStockIdAndInventoryDate(Long stockId, LocalDate inventoryDate);
}
