package com.oseor.daba.config;

import com.oseor.daba.farm.entity.Farm;
import com.oseor.daba.farm.repository.FarmRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(1)
public class FarmDataInitializer implements CommandLineRunner {

    private final FarmRepository farmRepository;

    @Override
    public void run(String... args) {
        if (farmRepository.count() == 0) {
            Farm defaultFarm = Farm.builder()
                    .name("Ferme Principale")
                    .address("Adresse par défaut")
                    .phone("0000000000")
                    .email("contact@ferme.local")
                    .build();
            farmRepository.save(defaultFarm);
            log.info("Ferme par défaut créée avec succès !");
        }
    }
}
