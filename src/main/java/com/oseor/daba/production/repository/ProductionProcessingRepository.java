package com.oseor.daba.production.repository;

import com.oseor.daba.production.entity.ProductionProcessing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionProcessingRepository extends JpaRepository<ProductionProcessing, Long> {
    Optional<ProductionProcessing> findByProductionLotId(Long productionLotId);
    boolean existsByProductionLotId(Long productionLotId);
}
