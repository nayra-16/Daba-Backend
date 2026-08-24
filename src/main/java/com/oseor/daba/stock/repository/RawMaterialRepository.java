package com.oseor.daba.stock.repository;

import com.oseor.daba.stock.entity.RawMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RawMaterialRepository extends JpaRepository<RawMaterial, Long> {
    Optional<RawMaterial> findByReference(String reference);
    boolean existsByReference(String reference);
    List<RawMaterial> findByCategory(String category);
    List<RawMaterial> findBySupplier(String supplier);

    @Query("SELECT r FROM RawMaterial r WHERE r.quantityAvailable <= r.quantityMinimum")
    List<RawMaterial> findLowStockMaterials();
}
