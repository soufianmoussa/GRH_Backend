package com.example.sirh.modules.organization.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.entity.ResponsableUniteEntity;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.organization.repository.ResponsableUniteRepository;
import com.example.sirh.modules.organization.repository.UniteStructurelleRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ResponsableUniteSeeder implements DataSeeder {

    private final ResponsableUniteRepository responsableUniteRepository;
    private final UniteStructurelleRepository uniteStructurelleRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "responsables-unite";
    }

    @Override
    public void seed() {
        List<UniteStructurelleEntity> unites = uniteStructurelleRepository.findAll();
        List<Agent> agents = agentRepository.findAll();

        if (unites.isEmpty() || agents.isEmpty()) {
            System.err.println("Required dependencies (UniteStructurelle, Agent) are missing. Please seed them first.");
            return;
        }

        List<ResponsableUniteEntity> responsables = List.of(
                ResponsableUniteEntity.builder()
                        .unite(unites.get(0)) // DIR-DG
                        .agent(agents.get(2)) // Omar Idrissi (P-DG)
                        .dateDebut(LocalDate.of(2023, 3, 10))
                        .build(),
                ResponsableUniteEntity.builder()
                        .unite(unites.get(2)) // SRV-PA
                        .agent(agents.get(1)) // Sara Benani (P-CHEF-PAIE)
                        .dateDebut(LocalDate.of(2023, 2, 20))
                        .build(),
                ResponsableUniteEntity.builder()
                        .unite(unites.get(1)) // DIV-RH
                        .agent(agents.get(7)) // Hassan Jabri (P-CHEF-RH)
                        .dateDebut(LocalDate.of(2023, 8, 15))
                        .build(),
                ResponsableUniteEntity.builder()
                        .unite(unites.get(3)) // DIR-FIN
                        .agent(agents.get(5)) // Khalid Naciri (P-DIR-FIN)
                        .dateDebut(LocalDate.of(2023, 6, 1))
                        .build(),
                ResponsableUniteEntity.builder()
                        .unite(unites.get(4)) // DIV-CPT
                        .agent(agents.get(6)) // Salma Boukhlif (P-CHEF-CPT)
                        .dateDebut(LocalDate.of(2023, 7, 10))
                        .build(),
                ResponsableUniteEntity.builder()
                        .unite(unites.get(5)) // DIR-SI
                        .agent(agents.get(3)) // Fatima Tazi (P-ADM-SI)
                        .dateDebut(LocalDate.of(2023, 4, 5))
                        .build()
        );

        responsableUniteRepository.saveAll(responsables);
        System.out.println("Seeded " + responsables.size() + " ResponsableUnite entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(responsableUniteRepository);
    }
}
