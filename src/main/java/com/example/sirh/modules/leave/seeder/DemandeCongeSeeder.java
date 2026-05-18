package com.example.sirh.modules.leave.seeder;

import com.example.sirh.modules.leave.entity.DemandeCongeEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.enums.LeaveStatus;
import com.example.sirh.modules.leave.enums.LeaveType;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DemandeCongeSeeder implements DataSeeder {

    private final DemandeCongeRepository repository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "demandes-conges";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();

        if (agents.size() < 3) {
            System.err.println("Required dependencies are missing to seed DemandesConges. Make sure you have at least 3 agents.");
            return;
        }

        List<DemandeCongeEntity> demandes = List.of(
                // Agent 1
                DemandeCongeEntity.builder()
                        .agent(agents.get(0))
                        .type(LeaveType.ANNUEL)
                        .statut(LeaveStatus.APPROUVEE)
                        .dateDebut(LocalDate.of(2023, 7, 10))
                        .dateFin(LocalDate.of(2023, 7, 24))
                        .duree(14)
                        .dateCreation(LocalDate.of(2023, 6, 1))
                        .commentaire("Congé d'été")
                        .build(),
                DemandeCongeEntity.builder()
                        .agent(agents.get(0))
                        .type(LeaveType.MALADIE)
                        .statut(LeaveStatus.APPROUVEE)
                        .dateDebut(LocalDate.of(2023, 10, 5))
                        .dateFin(LocalDate.of(2023, 10, 7))
                        .duree(3)
                        .dateCreation(LocalDate.of(2023, 10, 6))
                        .commentaire("Grippe saisonnière")
                        .build(),
                DemandeCongeEntity.builder()
                        .agent(agents.get(0))
                        .type(LeaveType.ANNUEL)
                        .statut(LeaveStatus.EN_ATTENTE)
                        .dateDebut(LocalDate.of(2024, 1, 2))
                        .dateFin(LocalDate.of(2024, 1, 9))
                        .duree(8)
                        .dateCreation(LocalDate.of(2023, 12, 10))
                        .commentaire("Vacances d'hiver")
                        .build(),

                // Agent 2
                DemandeCongeEntity.builder()
                        .agent(agents.get(1))
                        .type(LeaveType.MATERNITE)
                        .statut(LeaveStatus.APPROUVEE)
                        .dateDebut(LocalDate.of(2023, 3, 1))
                        .dateFin(LocalDate.of(2023, 6, 6))
                        .duree(98)
                        .dateCreation(LocalDate.of(2023, 1, 15))
                        .commentaire("Congé maternité")
                        .build(),
                DemandeCongeEntity.builder()
                        .agent(agents.get(1))
                        .type(LeaveType.ANNUEL)
                        .statut(LeaveStatus.REJETEE)
                        .dateDebut(LocalDate.of(2023, 8, 1))
                        .dateFin(LocalDate.of(2023, 8, 15))
                        .duree(15)
                        .dateCreation(LocalDate.of(2023, 7, 10))
                        .commentaire("Vacances d'août")
                        .build(),
                DemandeCongeEntity.builder()
                        .agent(agents.get(1))
                        .type(LeaveType.EXCEPTIONNEL)
                        .statut(LeaveStatus.APPROUVEE)
                        .dateDebut(LocalDate.of(2023, 11, 2))
                        .dateFin(LocalDate.of(2023, 11, 3))
                        .duree(2)
                        .dateCreation(LocalDate.of(2023, 10, 25))
                        .commentaire("Déménagement")
                        .build(),

                // Agent 3
                DemandeCongeEntity.builder()
                        .agent(agents.get(2))
                        .type(LeaveType.ANNUEL)
                        .statut(LeaveStatus.APPROUVEE)
                        .dateDebut(LocalDate.of(2023, 5, 10))
                        .dateFin(LocalDate.of(2023, 5, 20))
                        .duree(10)
                        .dateCreation(LocalDate.of(2023, 4, 15))
                        .commentaire("Vacances de printemps")
                        .build(),
                DemandeCongeEntity.builder()
                        .agent(agents.get(2))
                        .type(LeaveType.SANS_SOLDE)
                        .statut(LeaveStatus.APPROUVEE)
                        .dateDebut(LocalDate.of(2023, 9, 1))
                        .dateFin(LocalDate.of(2023, 9, 30))
                        .duree(30)
                        .dateCreation(LocalDate.of(2023, 7, 1))
                        .commentaire("Voyage personnel")
                        .build(),
                DemandeCongeEntity.builder()
                        .agent(agents.get(2))
                        .type(LeaveType.ANNUEL)
                        .statut(LeaveStatus.EN_ATTENTE)
                        .dateDebut(LocalDate.of(2024, 2, 1))
                        .dateFin(LocalDate.of(2024, 2, 7))
                        .duree(7)
                        .dateCreation(LocalDate.of(2024, 1, 5))
                        .commentaire("Séjour ski")
                        .build()
        );

        repository.saveAll(demandes);
        System.out.println("Seeded " + demandes.size() + " DemandesConges successfully.");
    }

    @Override
    public void clear() {
        safeClear(repository);
    }
}
