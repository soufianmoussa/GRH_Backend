package com.example.sirh.seeder.Diplome;

import com.example.sirh.entity.Diplome.TypeEtablissementEntity;
import com.example.sirh.repository.Diplome.TypeEtablissementRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TypeEtablissementSeeder implements DataSeeder {

    private final TypeEtablissementRepository repository;

    @Override
    public String getComponentName() {
        return "types-etablissement";
    }

    @Override
    public void seed() {
        List<TypeEtablissementEntity> types = List.of(
                new TypeEtablissementEntity(null, "PUB", "Public"),
                new TypeEtablissementEntity(null, "PRIV", "Privé"),
                new TypeEtablissementEntity(null, "ETR", "Étranger")
        );
        repository.saveAll(types);
        System.out.println("Seeded " + types.size() + " Types d'Etablissement successfully.");
    }

    @Override
    public void clear() {
        safeClear(repository);
    }
}
