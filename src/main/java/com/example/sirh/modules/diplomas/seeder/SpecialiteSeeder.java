package com.example.sirh.modules.diplomas.seeder;

import com.example.sirh.modules.diplomas.entity.FormationInitialeEntity;
import com.example.sirh.modules.diplomas.entity.SpecialiteEntity;
import com.example.sirh.modules.diplomas.repository.FormationInitialeRepository;
import com.example.sirh.modules.diplomas.repository.SpecialiteRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SpecialiteSeeder implements DataSeeder {

    private final SpecialiteRepository specialiteRepository;
    private final FormationInitialeRepository formationInitialeRepository;

    @Override
    public String getComponentName() {
        return "specialites-diplome";
    }

    @Override
    public void seed() {
        List<FormationInitialeEntity> formations = formationInitialeRepository.findAll();
        if (formations.isEmpty()) {
            System.err.println("Required dependency (FormationInitiale) is missing.");
            return;
        }

        FormationInitialeEntity ing = formations.stream().filter(f -> f.getCode().equals("ING")).findFirst().orElse(formations.get(0));
        FormationInitialeEntity mng = formations.stream().filter(f -> f.getCode().equals("MNG")).findFirst().orElse(formations.get(0));

        List<SpecialiteEntity> specialites = List.of(
                new SpecialiteEntity(null, "GL", "Génie Logiciel", ing),
                new SpecialiteEntity(null, "RST", "Réseaux et Télécommunications", ing),
                new SpecialiteEntity(null, "FIN", "Finance et Audit", mng),
                new SpecialiteEntity(null, "RH", "Ressources Humaines", mng)
        );
        specialiteRepository.saveAll(specialites);
        System.out.println("Seeded " + specialites.size() + " Specialites successfully.");
    }

    @Override
    public void clear() {
        safeClear(specialiteRepository);
    }
}
