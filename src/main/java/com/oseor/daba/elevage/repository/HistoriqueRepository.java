
package com.oseor.daba.elevage.repository;

import com.oseor.daba.elevage.entity.Historique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoriqueRepository extends JpaRepository<Historique, Long> {
    List<Historique> findByLotId(Long lotId);
    List<Historique> findByAnimalId(Long animalId);
}
