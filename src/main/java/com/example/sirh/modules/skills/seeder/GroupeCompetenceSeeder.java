package com.example.sirh.modules.skills.seeder;

import com.example.sirh.modules.skills.entity.GroupeCompetenceEntity;
import com.example.sirh.modules.skills.repository.GroupeCompetenceRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GroupeCompetenceSeeder implements DataSeeder {

    private final GroupeCompetenceRepository repository;

    @Override
    public String getComponentName() {
        return "groupes-competences";
    }

    @Override
    public void seed() {
        List<GroupeCompetenceEntity> groupes = List.of(
                GroupeCompetenceEntity.builder().name("Compétences Techniques (Hard Skills)").description("Savoir-faire métier").build(),
                GroupeCompetenceEntity.builder().name("Compétences Comportementales (Soft Skills)").description("Savoir-être").build(),
                GroupeCompetenceEntity.builder().name("Compétences Managériales").description("Aptitudes au management et leadership").build(),
                GroupeCompetenceEntity.builder().name("Compétences Linguistiques").description("Maîtrise des langues étrangères").build()
        );
        repository.saveAll(groupes);
        System.out.println("Seeded " + groupes.size() + " Groupes de Competences successfully.");
    }

    @Override
    public void clear() {
        safeClear(repository);
    }
}
