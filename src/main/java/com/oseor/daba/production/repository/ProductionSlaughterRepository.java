package com.oseor.daba.production.repository;

import com.oseor.daba.production.entity.ProductionSlaughter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionSlaughterRepository extends JpaRepository<ProductionSlaughter, Long> {
    Optional<ProductionSlaughter> findByProductionLotId(Long productionLotId);
    boolean existsByProductionLotId(Long productionLotId);
}
