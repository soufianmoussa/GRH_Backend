package com.example.sirh.modules.career.seeder;

import com.example.sirh.modules.career.entity.EchelonEntity;
import com.example.sirh.modules.career.entity.EchelleEntity;
import com.example.sirh.modules.career.repository.EchelonRepository;
import com.example.sirh.modules.career.repository.EchelleRepository;
import com.example.sirh.shared.seeder.DataSeeder;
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
