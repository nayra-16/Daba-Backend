package com.oseor.daba.production.repository;

import com.oseor.daba.production.entity.ProductionHistoryEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionHistoryEventRepository extends JpaRepository<ProductionHistoryEvent, Long> {
    List<ProductionHistoryEvent> findByProductionLotIdOrderByEventDateAscEventTimeAsc(Long productionLotId);

    List<ProductionHistoryEvent> findAllByOrderByEventDateDescEventTimeDesc();
}
