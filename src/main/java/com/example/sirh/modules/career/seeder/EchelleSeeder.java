package com.example.sirh.modules.career.seeder;

import com.example.sirh.modules.career.entity.EchelleEntity;
import com.example.sirh.modules.career.repository.EchelleRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EchelleSeeder implements DataSeeder {

    private final EchelleRepository repository;

    @Override
    public String getComponentName() {
        return "situation_echelle";
    }

    @Override
    public void seed() {
        List<EchelleEntity> records = List.of(
                new EchelleEntity(null, "Echelle 6",  "Échelle 6 : Adjoint Technique / Agent d'exécution",                "Baccalauréat"),
                new EchelleEntity(null, "Echelle 8",  "Échelle 8 : Technicien / Rédacteur",                                "DUT"),
                new EchelleEntity(null, "Echelle 9",  "Échelle 9 : Technicien de 3ème grade / Rédacteur principal",        "Licence"),
                new EchelleEntity(null, "Echelle 10", "Échelle 10 : Administrateur de 3ème grade / Ingénieur d'application","Licence"),
                new EchelleEntity(null, "Echelle 11", "Échelle 11 : Administrateur de 2ème grade / Ingénieur d'état",       "Master"),
                new EchelleEntity(null, "Hors Ech",   "Hors Échelle : Administrateur de 1er grade / Ingénieur en chef",     "Doctorat")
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
