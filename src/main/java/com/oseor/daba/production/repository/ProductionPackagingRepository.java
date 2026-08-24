package com.oseor.daba.production.repository;

import com.oseor.daba.production.entity.ProductionPackaging;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionPackagingRepository extends JpaRepository<ProductionPackaging, Long> {
    Optional<ProductionPackaging> findByProductionLotId(Long productionLotId);
    Optional<ProductionPackaging> findByProductionLotNumber(String productionLotNumber);
    boolean existsByProductionLotId(Long productionLotId);
    boolean existsByProductionLotNumber(String productionLotNumber);
}
