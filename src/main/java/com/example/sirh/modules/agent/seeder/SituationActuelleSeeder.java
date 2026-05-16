package com.example.sirh.modules.agent.seeder;

import com.example.sirh.modules.agent.entity.SituationActuelleEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.SituationActuelleRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SituationActuelleSeeder implements DataSeeder {

    private final SituationActuelleRepository situationActuelleRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "situation-actuelle";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();

        if (agents.size() < 3) {
            System.err.println("Required dependencies are missing to seed SituationActuelle. Make sure you have at least 3 agents.");
            return;
        }

        List<SituationActuelleEntity> situations = List.of(
                // Agent 1
                SituationActuelleEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .structure("Direction des Systèmes d'Information")
                        .ordre(1)
                        .fonction("Ingénieur Logiciel Senior")
                        .dateDebut(LocalDate.of(2015, 1, 1))
                        .dateFin(LocalDate.of(2018, 12, 31))
                        .observation("Promotion après 3 ans")
                        .build(),
                SituationActuelleEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .structure("Direction des Systèmes d'Information")
                        .ordre(2)
                        .fonction("Chef de Projet Technique")
                        .dateDebut(LocalDate.of(2019, 1, 1))
                        .dateFin(LocalDate.of(2022, 12, 31))
                        .observation("Responsable d'équipe")
                        .build(),
                SituationActuelleEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .structure("Direction de l'Innovation")
                        .ordre(3)
                        .fonction("Directeur Technique")
                        .dateDebut(LocalDate.of(2023, 1, 1))
                        .dateFin(null)
                        .observation("Poste actuel")
                        .build(),

                // Agent 2
                SituationActuelleEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .structure("Service Développement")
                        .ordre(1)
                        .fonction("Développeur Front-End")
                        .dateDebut(LocalDate.of(2017, 3, 1))
                        .dateFin(LocalDate.of(2020, 2, 28))
                        .observation("Intégration initiale")
                        .build(),
                SituationActuelleEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .structure("Service Développement")
                        .ordre(2)
                        .fonction("Tech Lead Front-End")
                        .dateDebut(LocalDate.of(2020, 3, 1))
                        .dateFin(LocalDate.of(2022, 8, 31))
                        .observation("Encadrement des juniors")
                        .build(),
                SituationActuelleEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .structure("Département Architecture")
                        .ordre(3)
                        .fonction("Architecte Logiciel")
                        .dateDebut(LocalDate.of(2022, 9, 1))
                        .dateFin(null)
                        .observation("Poste actuel")
                        .build(),

                // Agent 3
                SituationActuelleEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .structure("Département R&D")
                        .ordre(1)
                        .fonction("Analyste de Données")
                        .dateDebut(LocalDate.of(2016, 6, 1))
                        .dateFin(LocalDate.of(2019, 5, 31))
                        .observation("Première affectation")
                        .build(),
                SituationActuelleEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .structure("Département R&D")
                        .ordre(2)
                        .fonction("Data Scientist")
                        .dateDebut(LocalDate.of(2019, 6, 1))
                        .dateFin(LocalDate.of(2021, 12, 31))
                        .observation("Spécialisation Machine Learning")
                        .build(),
                SituationActuelleEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .structure("Direction Stratégie")
                        .ordre(3)
                        .fonction("Lead Data Scientist")
                        .dateDebut(LocalDate.of(2022, 1, 1))
                        .dateFin(null)
                        .observation("Poste actuel")
                        .build()
        );

        situationActuelleRepository.saveAll(situations);
        System.out.println("Seeded " + situations.size() + " SituationActuelles successfully.");
    }

    @Override
    public void clear() {
        safeClear(situationActuelleRepository);
    }
}
