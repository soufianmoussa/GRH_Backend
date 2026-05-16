package com.example.sirh.modules.organization.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.PosteRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AffectationAgentPosteSeeder implements DataSeeder {

    private final AffectationAgentPosteRepository affectationAgentPosteRepository;
    private final AgentRepository agentRepository;
    private final PosteRepository posteRepository;

    @Override
    public String getComponentName() {
        return "affectationsAgentPoste";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();
        List<PosteEntity> postes = posteRepository.findAll();

        if (agents.isEmpty() || postes.isEmpty()) {
            System.err.println("Required dependencies (Agent, Poste) are missing. Please seed them first.");
            return;
        }

        List<AffectationAgentPosteEntity> affectations = List.of(
                // P-DG -> Omar Idrissi (agents.get(2))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(2))
                        .poste(postes.get(0))
                        .dateDebut(LocalDate.of(2023, 3, 10))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Affectation initiale")
                        .build(),
                // P-DEV-FS -> Youssef El Amrani (agents.get(4))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(4))
                        .poste(postes.get(1))
                        .dateDebut(LocalDate.of(2023, 5, 12))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Nouvelle recrue")
                        .build(),
                // P-ADM-SI -> Fatima Tazi (agents.get(3))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(3))
                        .poste(postes.get(2))
                        .dateDebut(LocalDate.of(2023, 4, 5))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Affectation suite à mutation")
                        .build(),
                // P-CHEF-PAIE -> Sara Benani (agents.get(1))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(1))
                        .poste(postes.get(3))
                        .dateDebut(LocalDate.of(2023, 2, 20))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Promotion")
                        .build(),
                // P-CHEF-RH -> Hassan Jabri (agents.get(7))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(7))
                        .poste(postes.get(4))
                        .dateDebut(LocalDate.of(2023, 8, 15))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Nouvelle affectation")
                        .build(),
                // P-DIR-FIN -> Khalid Naciri (agents.get(5))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(5))
                        .poste(postes.get(5))
                        .dateDebut(LocalDate.of(2023, 6, 1))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Nouvelle affectation")
                        .build(),
                // P-CHEF-CPT -> Salma Boukhlif (agents.get(6))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(6))
                        .poste(postes.get(6))
                        .dateDebut(LocalDate.of(2023, 7, 10))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Nouvelle affectation")
                        .build(),
                // P-DEV-FRONT -> Ahmed Alami (agents.get(0))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(0))
                        .poste(postes.get(7))
                        .dateDebut(LocalDate.of(2023, 1, 15))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Nouvelle affectation")
                        .build(),
                // P-ASST-DG -> Amine Bouzid (agents.get(8))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(8))
                        .poste(postes.get(8))
                        .dateDebut(LocalDate.of(2023, 9, 1))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Nouvelle affectation")
                        .build(),
                // P-GEST-RH -> Meryem Chraibi (agents.get(9))
                AffectationAgentPosteEntity.builder()
                        .agent(agents.get(9))
                        .poste(postes.get(9))
                        .dateDebut(LocalDate.of(2023, 10, 5))
                        .statut(StatutAffectation.ACTIVE)
                        .motif("Nouvelle affectation")
                        .build()
        );

        affectationAgentPosteRepository.saveAll(affectations);
        System.out.println("Seeded " + affectations.size() + " AffectationAgentPoste entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(affectationAgentPosteRepository);
    }
}
