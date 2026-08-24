package com.oseor.daba.stock.repository;

import com.oseor.daba.stock.entity.StockAlert;
import com.oseor.daba.stock.entity.StockAlertLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockAlertRepository extends JpaRepository<StockAlert, Long> {
    List<StockAlert> findByResolvedFalse();
    List<StockAlert> findByAlertLevel(StockAlertLevel alertLevel);
    List<StockAlert> findByStockId(Long stockId);
    List<StockAlert> findByRawMaterialId(Long rawMaterialId);
    long countByResolvedFalse();
    long countByAlertLevelAndResolvedFalse(StockAlertLevel alertLevel);
}
