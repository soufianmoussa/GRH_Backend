package com.example.sirh.seeder.referentielDesCompetences;

import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import com.example.sirh.repository.referentielDesCompetences.CompetenceRepository;
import com.example.sirh.repository.referentielDesCompetences.GroupeCompetenceRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CompetenceSeeder implements DataSeeder {

    private final CompetenceRepository competenceRepository;
    private final GroupeCompetenceRepository groupeCompetenceRepository;

    @Override
    public String getComponentName() {
        return "competences";
    }

    @Override
    public void seed() {
        List<GroupeCompetenceEntity> groupes = groupeCompetenceRepository.findAll();
        if (groupes.isEmpty()) {
            System.err.println("Required dependency (GroupeCompetence) is missing. Please seed them first.");
            return;
        }

        List<CompetenceEntity> competences = List.of(
                CompetenceEntity.builder().competence("Développement Java/Spring Boot").description("Maîtrise de l'écosystème Java backend").groupe(groupes.get(0)).build(),
                CompetenceEntity.builder().competence("Développement Angular").description("Création d'interfaces frontend interactives").groupe(groupes.get(0)).build(),
                CompetenceEntity.builder().competence("Administration Bases de Données (SQL)").description("Gestion et optimisation de DB").groupe(groupes.get(0)).build(),
                CompetenceEntity.builder().competence("Gestion de projet Agile/Scrum").description("Pilotage de projets informatiques").groupe(groupes.get(0)).build(),
                CompetenceEntity.builder().competence("Comptabilité Générale").description("Maîtrise des normes comptables").groupe(groupes.get(0)).build(),
                
                CompetenceEntity.builder().competence("Communication Orale").description("Aptitude à s'exprimer clairement").groupe(groupes.get(1)).build(),
                CompetenceEntity.builder().competence("Travail en équipe").description("Capacité de collaboration").groupe(groupes.get(1)).build(),
                CompetenceEntity.builder().competence("Résolution de problèmes").description("Adaptation aux situations complexes").groupe(groupes.get(1)).build(),
                
                CompetenceEntity.builder().competence("Leadership").description("Capacité à fédérer une équipe").groupe(groupes.get(2)).build(),
                CompetenceEntity.builder().competence("Gestion des conflits").description("Capacité à désamorcer des situations difficiles").groupe(groupes.get(2)).build(),
                
                CompetenceEntity.builder().competence("Anglais Professionnel").description("Lu, écrit, parlé en milieu pro").groupe(groupes.get(3)).build(),
                CompetenceEntity.builder().competence("Français Professionnel").description("Communication bilingue fluide").groupe(groupes.get(3)).build()
        );
        competenceRepository.saveAll(competences);
        System.out.println("Seeded " + competences.size() + " Competences successfully.");
    }

    @Override
    public void clear() {
        safeClear(competenceRepository);
    }
}
