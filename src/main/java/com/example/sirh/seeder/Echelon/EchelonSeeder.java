package com.example.sirh.seeder.Echelon;

import com.example.sirh.entity.Echelon.EchelonEntity;
import com.example.sirh.entity.echelle.EchelleEntity;
import com.example.sirh.repository.Echelon.EchelonRepository;
import com.example.sirh.repository.echelle.EchelleRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class EchelonSeeder implements DataSeeder {

    private final EchelonRepository repository;
    private final EchelleRepository echelleRepository;

    @Override
    public String getComponentName() {
        return "situation_echelons";
    }

    @Override
    public void seed() {
        List<EchelleEntity> echelles = echelleRepository.findAll();
        List<EchelonEntity> records = new ArrayList<>();

        for (EchelleEntity echelle : echelles) {
            // Create only 3 echelons per Echelle
            for (int i = 1; i <= 3; i++) {
                records.add(new EchelonEntity(
                        null, 
                        "Echelon " + i, 
                        "Échelon " + i + " de l'échelle " + echelle.getEchelle(), 
                        echelle
                ));
            }
        }

        repository.saveAll(records);
        System.out.println("Seeded " + records.size() + " static EchelonEntity successfully.");
    }

    @Override
    public void clear() {
        repository.deleteAll();
        System.out.println("Cleared EchelonEntity successfully.");
    }
}
