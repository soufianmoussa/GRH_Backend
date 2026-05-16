package com.example.sirh.modules.diplomas.seeder;

import com.example.sirh.modules.diplomas.entity.FormationInitialeEntity;
import com.example.sirh.modules.diplomas.repository.FormationInitialeRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FormationInitialeSeeder implements DataSeeder {

    private final FormationInitialeRepository repository;

    @Override
    public String getComponentName() {
        return "formations-initiales";
    }

    @Override
    public void seed() {
        List<FormationInitialeEntity> formations = List.of(
                new FormationInitialeEntity(null, "ING", "Ingénierie"),
                new FormationInitialeEntity(null, "MNG", "Management et Gestion"),
                new FormationInitialeEntity(null, "SCI", "Sciences Expérimentales")
        );
        repository.saveAll(formations);
        System.out.println("Seeded " + formations.size() + " Formations Initiales successfully.");
    }

    @Override
    public void clear() {
        safeClear(repository);
    }
}
