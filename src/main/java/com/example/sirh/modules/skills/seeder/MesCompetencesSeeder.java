package com.example.sirh.modules.skills.seeder;

import com.example.sirh.modules.skills.entity.MesCompetencesEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.skills.repository.MesCompetencesRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MesCompetencesSeeder implements DataSeeder {

    private final MesCompetencesRepository mesCompetencesRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "mes-competences";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();

        if (agents.size() < 3) {
            System.err.println("Required dependencies are missing to seed MesCompetences. Make sure you have at least 3 agents.");
            return;
        }

        List<MesCompetencesEntity> competences = List.of(
                // Agent 1
                MesCompetencesEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .competence("Java Spring Boot")
                        .type("Technique")
                        .niveau("Expert")
                        .dateAcquisition(LocalDate.of(2018, 5, 10))
                        .dateDerniereMiseAJour(LocalDate.of(2023, 10, 1))
                        .build(),
                MesCompetencesEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .competence("Gestion de Projet")
                        .type("Managériale")
                        .niveau("Avancé")
                        .dateAcquisition(LocalDate.of(2019, 8, 15))
                        .dateDerniereMiseAJour(LocalDate.of(2023, 9, 20))
                        .build(),
                MesCompetencesEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .competence("Anglais Professionnel")
                        .type("Linguistique")
                        .niveau("Courant")
                        .dateAcquisition(LocalDate.of(2015, 9, 1))
                        .dateDerniereMiseAJour(LocalDate.of(2022, 1, 15))
                        .build(),

                // Agent 2
                MesCompetencesEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .competence("Angular & TypeScript")
                        .type("Technique")
                        .niveau("Avancé")
                        .dateAcquisition(LocalDate.of(2020, 3, 10))
                        .dateDerniereMiseAJour(LocalDate.of(2023, 11, 5))
                        .build(),
                MesCompetencesEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .competence("Communication d'Entreprise")
                        .type("Transversale")
                        .niveau("Expert")
                        .dateAcquisition(LocalDate.of(2017, 6, 20))
                        .dateDerniereMiseAJour(LocalDate.of(2022, 5, 10))
                        .build(),
                MesCompetencesEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .competence("Français Professionnel")
                        .type("Linguistique")
                        .niveau("Bilingue")
                        .dateAcquisition(LocalDate.of(2010, 9, 1))
                        .dateDerniereMiseAJour(LocalDate.of(2023, 1, 1))
                        .build(),

                // Agent 3
                MesCompetencesEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .competence("PostgreSQL & Optimisation")
                        .type("Technique")
                        .niveau("Expert")
                        .dateAcquisition(LocalDate.of(2016, 4, 15))
                        .dateDerniereMiseAJour(LocalDate.of(2023, 12, 10))
                        .build(),
                MesCompetencesEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .competence("Analyse de Données")
                        .type("Technique")
                        .niveau("Avancé")
                        .dateAcquisition(LocalDate.of(2021, 2, 20))
                        .dateDerniereMiseAJour(LocalDate.of(2023, 8, 25))
                        .build(),
                MesCompetencesEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .competence("Résolution de Problèmes")
                        .type("Transversale")
                        .niveau("Expert")
                        .dateAcquisition(LocalDate.of(2018, 11, 5))
                        .dateDerniereMiseAJour(LocalDate.of(2023, 7, 15))
                        .build()
        );

        mesCompetencesRepository.saveAll(competences);
        System.out.println("Seeded " + competences.size() + " MesCompetences successfully.");
    }

    @Override
    public void clear() {
        safeClear(mesCompetencesRepository);
    }
}
