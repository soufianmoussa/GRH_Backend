package com.example.sirh.modules.agent.seeder;

import com.example.sirh.modules.agent.entity.DemandeAttestationEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.DemandeAttestationRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DemandeAttestationSeeder implements DataSeeder {

    private final DemandeAttestationRepository demandeAttestationRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "demande-attestations";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();

        if (agents.size() < 3) {
            System.err.println("Required dependencies are missing to seed DemandeAttestation. Make sure you have at least 3 agents.");
            return;
        }

        List<DemandeAttestationEntity> demandes = List.of(
                // Agent 1
                DemandeAttestationEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .type("Attestation de Travail")
                        .numero("ATT-2023-001")
                        .dateCreation(LocalDate.of(2023, 1, 15))
                        .statut("Validée")
                        .build(),
                DemandeAttestationEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .type("Attestation de Salaire")
                        .numero("ATT-2023-045")
                        .dateCreation(LocalDate.of(2023, 6, 20))
                        .statut("En attente")
                        .build(),
                DemandeAttestationEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .type("Certificat de Congé")
                        .numero("ATT-2023-089")
                        .dateCreation(LocalDate.of(2023, 12, 5))
                        .statut("Traitée")
                        .build(),

                // Agent 2
                DemandeAttestationEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .type("Attestation de Travail")
                        .numero("ATT-2023-012")
                        .dateCreation(LocalDate.of(2023, 2, 10))
                        .statut("Validée")
                        .build(),
                DemandeAttestationEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .type("Attestation de Salaire")
                        .numero("ATT-2023-056")
                        .dateCreation(LocalDate.of(2023, 7, 15))
                        .statut("Traitée")
                        .build(),
                DemandeAttestationEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .type("Attestation Irrévocable de Salaire")
                        .numero("ATT-2023-098")
                        .dateCreation(LocalDate.of(2023, 11, 20))
                        .statut("En attente")
                        .build(),

                // Agent 3
                DemandeAttestationEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .type("Attestation de Travail")
                        .numero("ATT-2023-023")
                        .dateCreation(LocalDate.of(2023, 3, 5))
                        .statut("Validée")
                        .build(),
                DemandeAttestationEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .type("Certificat de Congé")
                        .numero("ATT-2023-067")
                        .dateCreation(LocalDate.of(2023, 8, 10))
                        .statut("Traitée")
                        .build(),
                DemandeAttestationEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .type("Attestation de Salaire")
                        .numero("ATT-2023-110")
                        .dateCreation(LocalDate.of(2023, 12, 15))
                        .statut("En attente")
                        .build()
        );

        demandeAttestationRepository.saveAll(demandes);
        System.out.println("Seeded " + demandes.size() + " DemandeAttestations successfully.");
    }

    @Override
    public void clear() {
        safeClear(demandeAttestationRepository);
    }
}
