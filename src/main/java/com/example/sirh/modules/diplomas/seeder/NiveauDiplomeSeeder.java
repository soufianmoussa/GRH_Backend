package com.example.sirh.modules.diplomas.seeder;

import com.example.sirh.modules.diplomas.entity.NiveauDiplomeEntity;
import com.example.sirh.modules.diplomas.repository.NiveauDiplomeRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class NiveauDiplomeSeeder implements DataSeeder {

    private final NiveauDiplomeRepository repository;

    @Override
    public String getComponentName() {
        return "niveaux-diplome";
    }

    @Override
    public void seed() {
        List<NiveauDiplomeEntity> niveaux = List.of(
                new NiveauDiplomeEntity(null, "BAC+2", "Technicien Spécialisé"),
                new NiveauDiplomeEntity(null, "BAC+3", "Licence / Bachelor"),
                new NiveauDiplomeEntity(null, "BAC+5", "Master / Cycle d'Ingénieur"),
                new NiveauDiplomeEntity(null, "BAC+8", "Doctorat")
        );
        repository.saveAll(niveaux);
        System.out.println("Seeded " + niveaux.size() + " Niveaux de Diplome successfully.");
    }

    @Override
    public void clear() {
        safeClear(repository);
    }
}
