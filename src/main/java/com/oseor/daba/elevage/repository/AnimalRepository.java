
package com.oseor.daba.elevage.repository;

import com.oseor.daba.elevage.entity.Animal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnimalRepository extends JpaRepository<Animal, Long> {
    List<Animal> findByLotId(Long lotId);
}
