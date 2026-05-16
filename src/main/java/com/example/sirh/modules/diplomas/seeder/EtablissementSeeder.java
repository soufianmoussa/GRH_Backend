package com.example.sirh.modules.diplomas.seeder;

import com.example.sirh.modules.diplomas.entity.EtablissementEntity;
import com.example.sirh.modules.diplomas.entity.TypeEtablissementEntity;
import com.example.sirh.modules.diplomas.repository.EtablissementRepository;
import com.example.sirh.modules.diplomas.repository.TypeEtablissementRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EtablissementSeeder implements DataSeeder {

    private final EtablissementRepository etablissementRepository;
    private final TypeEtablissementRepository typeEtablissementRepository;

    @Override
    public String getComponentName() {
        return "etablissements";
    }

    @Override
    public void seed() {
        List<TypeEtablissementEntity> types = typeEtablissementRepository.findAll();
        if (types.isEmpty()) {
            System.err.println("Required dependency (TypeEtablissement) is missing.");
            return;
        }

        TypeEtablissementEntity pub = types.stream().filter(t -> t.getCode().equals("PUB")).findFirst().orElse(types.get(0));
        TypeEtablissementEntity priv = types.stream().filter(t -> t.getCode().equals("PRIV")).findFirst().orElse(types.get(0));

        List<EtablissementEntity> etabs = List.of(
                new EtablissementEntity(null, "EMI", "Ecole Mohammadia d'Ingénieurs", pub),
                new EtablissementEntity(null, "INPT", "Institut National des Postes et Télécommunications", pub),
                new EtablissementEntity(null, "UIR", "Université Internationale de Rabat", priv),
                new EtablissementEntity(null, "ENCG", "Ecole Nationale de Commerce et de Gestion", pub)
        );
        etablissementRepository.saveAll(etabs);
        System.out.println("Seeded " + etabs.size() + " Etablissements successfully.");
    }

    @Override
    public void clear() {
        safeClear(etablissementRepository);
    }
}
