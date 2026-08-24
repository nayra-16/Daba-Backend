package com.oseor.daba.production.repository;

import com.oseor.daba.production.entity.ProductionCutting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionCuttingRepository extends JpaRepository<ProductionCutting, Long> {
    Optional<ProductionCutting> findByProductionLotId(Long productionLotId);
    boolean existsByProductionLotId(Long productionLotId);
}
