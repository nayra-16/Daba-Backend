package com.oseor.daba.production.repository;

import com.oseor.daba.production.entity.ProductionQualityCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionQualityCheckRepository extends JpaRepository<ProductionQualityCheck, Long> {
    Optional<ProductionQualityCheck> findByProductionLotId(Long productionLotId);
    boolean existsByProductionLotId(Long productionLotId);
}
