package com.example.sirh.modules.training.seeder;

import com.example.sirh.modules.training.entity.FormationEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.training.repository.FormationRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FormationSeeder implements DataSeeder {

    private final FormationRepository formationRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "consultation-formations";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();

        if (agents.size() < 3) {
            System.err.println("Required dependencies are missing to seed ConsultationFormations. Make sure you have at least 3 agents.");
            return;
        }

        List<FormationEntity> formations = List.of(
                // Formations for Agent 1
                FormationEntity.builder()
                        .agent(agents.get(0))
                        .intituleFormation("Formation en Management et Leadership")
                        .intituleStage("Stage Pratique en Gestion d'équipe")
                        .dateDebut(LocalDate.of(2021, 5, 10))
                        .dateFin(LocalDate.of(2021, 5, 20))
                        .build(),
                FormationEntity.builder()
                        .agent(agents.get(0))
                        .intituleFormation("Communication Professionnelle")
                        .intituleStage("Atelier de Communication")
                        .dateDebut(LocalDate.of(2022, 9, 15))
                        .dateFin(LocalDate.of(2022, 9, 18))
                        .build(),
                FormationEntity.builder()
                        .agent(agents.get(0))
                        .intituleFormation("Formation Avancée en Spring Boot")
                        .intituleStage("Projet Pratique Spring Boot")
                        .dateDebut(LocalDate.of(2023, 2, 5))
                        .dateFin(LocalDate.of(2023, 3, 5))
                        .build(),

                // Formations for Agent 2
                FormationEntity.builder()
                        .agent(agents.get(1))
                        .intituleFormation("Sécurité Informatique")
                        .intituleStage("Atelier sur la cybersécurité")
                        .dateDebut(LocalDate.of(2020, 10, 1))
                        .dateFin(LocalDate.of(2020, 10, 5))
                        .build(),
                FormationEntity.builder()
                        .agent(agents.get(1))
                        .intituleFormation("Gestion de Projets Agiles")
                        .intituleStage("Certification Scrum Master")
                        .dateDebut(LocalDate.of(2021, 11, 12))
                        .dateFin(LocalDate.of(2021, 11, 14))
                        .build(),
                FormationEntity.builder()
                        .agent(agents.get(1))
                        .intituleFormation("Analyse de Données avec Python")
                        .intituleStage("Projet Data Science")
                        .dateDebut(LocalDate.of(2023, 4, 10))
                        .dateFin(LocalDate.of(2023, 4, 25))
                        .build(),

                // Formations for Agent 3
                FormationEntity.builder()
                        .agent(agents.get(2))
                        .intituleFormation("Développement Frontend avec Angular")
                        .intituleStage("Stage Développement UI/UX")
                        .dateDebut(LocalDate.of(2021, 3, 15))
                        .dateFin(LocalDate.of(2021, 4, 15))
                        .build(),
                FormationEntity.builder()
                        .agent(agents.get(2))
                        .intituleFormation("Bases de Données PostgreSQL")
                        .intituleStage("Optimisation SQL")
                        .dateDebut(LocalDate.of(2022, 6, 20))
                        .dateFin(LocalDate.of(2022, 6, 25))
                        .build(),
                FormationEntity.builder()
                        .agent(agents.get(2))
                        .intituleFormation("Anglais Professionnel")
                        .intituleStage("Atelier Business English")
                        .dateDebut(LocalDate.of(2023, 1, 10))
                        .dateFin(LocalDate.of(2023, 2, 10))
                        .build()
        );

        formationRepository.saveAll(formations);
        System.out.println("Seeded " + formations.size() + " ConsultationFormations successfully.");
    }

    @Override
    public void clear() {
        safeClear(formationRepository);
    }
}
