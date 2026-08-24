
package com.oseor.daba.elevage.repository;

import com.oseor.daba.elevage.entity.Poulailler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PoulaillerRepository extends JpaRepository<Poulailler, Long> {
    List<Poulailler> findByFarmId(Long farmId);
}
