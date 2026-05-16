package com.example.sirh.modules.career.seeder;

import com.example.sirh.modules.career.entity.EchelleEntity;
import com.example.sirh.modules.diplomas.entity.NiveauDiplomeEntity;
import com.example.sirh.modules.career.repository.EchelleRepository;
import com.example.sirh.modules.diplomas.repository.NiveauDiplomeRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EchelleSeeder implements DataSeeder {

    private final EchelleRepository repository;
    private final NiveauDiplomeRepository niveauDiplomeRepository;

    @Override
    public String getComponentName() {
        return "situation_echelle";
    }

    @Override
    public void seed() {
        List<NiveauDiplomeEntity> diplomes = niveauDiplomeRepository.findAll();
        
        NiveauDiplomeEntity niv6 = diplomes.size() > 0 ? diplomes.get(0 % diplomes.size()) : null;
        NiveauDiplomeEntity niv8 = diplomes.size() > 0 ? diplomes.get(1 % diplomes.size()) : null;
        NiveauDiplomeEntity niv9 = diplomes.size() > 0 ? diplomes.get(2 % diplomes.size()) : null;
        NiveauDiplomeEntity niv10 = diplomes.size() > 0 ? diplomes.get(3 % diplomes.size()) : null;
        NiveauDiplomeEntity niv11 = diplomes.size() > 0 ? diplomes.get(4 % diplomes.size()) : null;
        NiveauDiplomeEntity nivHe = diplomes.size() > 0 ? diplomes.get(5 % diplomes.size()) : null;

        List<EchelleEntity> records = List.of(
                new EchelleEntity(null, "Echelle 6", "Échelle 6 : Adjoint Technique / Agent d'exécution", niv6),
                new EchelleEntity(null, "Echelle 8", "Échelle 8 : Technicien / Rédacteur", niv8),
                new EchelleEntity(null, "Echelle 9", "Échelle 9 : Technicien de 3ème grade / Rédacteur principal", niv9),
                new EchelleEntity(null, "Echelle 10", "Échelle 10 : Administrateur de 3ème grade / Ingénieur d'application", niv10),
                new EchelleEntity(null, "Echelle 11", "Échelle 11 : Administrateur de 2ème grade / Ingénieur d'état", niv11),
                new EchelleEntity(null, "Hors Ech", "Hors Échelle : Administrateur de 1er grade / Ingénieur en chef", nivHe)
        );

        repository.saveAll(records);
        System.out.println("Seeded " + records.size() + " static EchelleEntity successfully.");
    }

    @Override
    public void clear() {
        repository.deleteAll();
        System.out.println("Cleared EchelleEntity successfully.");
    }
}
