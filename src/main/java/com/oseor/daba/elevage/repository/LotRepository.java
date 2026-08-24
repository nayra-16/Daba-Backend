
package com.oseor.daba.elevage.repository;

import com.oseor.daba.elevage.entity.Lot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LotRepository extends JpaRepository<Lot, Long> {
    List<Lot> findByFarmId(Long farmId);
}
