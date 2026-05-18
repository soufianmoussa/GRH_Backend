package com.example.sirh.modules.organization.seeder;

import com.example.sirh.modules.organization.entity.FonctionEntity;
import com.example.sirh.modules.organization.repository.FonctionRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FonctionSeeder implements DataSeeder {

    private final FonctionRepository fonctionRepository;

    @Override
    public String getComponentName() {
        return "fonctions";
    }

    @Override
    public void seed() {
        List<FonctionEntity> fonctions = List.of(
                new FonctionEntity(null, "DIR", "Directeur", LocalDate.of(2020, 1, 1), null),
                new FonctionEntity(null, "CHEF-DIV", "Chef de Division", LocalDate.of(2020, 1, 1), null),
                new FonctionEntity(null, "CHEF-SRV", "Chef de Service", LocalDate.of(2020, 1, 1), null),
                new FonctionEntity(null, "CONS-TECH", "Conseiller Technique", LocalDate.of(2021, 6, 1), null),
                new FonctionEntity(null, "EXP-METIER", "Expert Métier", LocalDate.of(2022, 3, 15), null)
        );

        fonctionRepository.saveAll(fonctions);
        System.out.println("Seeded " + fonctions.size() + " Fonction entries successfully.");
    }

    @Override
    public void clear() {
        fonctionRepository.deleteAll();
        System.out.println("Cleared Fonction data successfully.");
    }
}
