
package com.oseor.daba.elevage.repository;

import com.oseor.daba.elevage.entity.Alimentation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlimentationRepository extends JpaRepository<Alimentation, Long> {
    List<Alimentation> findByLotId(Long lotId);
}
