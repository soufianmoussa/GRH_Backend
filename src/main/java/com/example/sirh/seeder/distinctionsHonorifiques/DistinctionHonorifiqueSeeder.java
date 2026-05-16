package com.example.sirh.seeder.distinctionsHonorifiques;

import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.distinctionsHonorifiques.DistinctionHonorifique;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.distinctionsHonorifiques.DistinctionHonorifiqueRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DistinctionHonorifiqueSeeder implements DataSeeder {

    private final DistinctionHonorifiqueRepository distinctionHonorifiqueRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "distinctionsHonorifiques";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            System.err.println("Required dependency (Agent) is missing. Please seed agents first.");
            return;
        }

        List<DistinctionHonorifique> distinctions = List.of(
                DistinctionHonorifique.builder()
                        .matricule(agents.get(0).getMatricule())
                        .dateEffet(LocalDate.of(2022, 7, 30))
                        .distinction("Ordre National du Mérite")
                        .build(),
                DistinctionHonorifique.builder()
                        .matricule(agents.get(1).getMatricule())
                        .dateEffet(LocalDate.of(2021, 5, 1))
                        .distinction("Chevalier")
                        .build(),
                DistinctionHonorifique.builder()
                        .matricule(agents.get(2).getMatricule())
                        .dateEffet(LocalDate.of(2019, 11, 18))
                        .distinction("Officier")
                        .build(),
                DistinctionHonorifique.builder()
                        .matricule(agents.get(3).getMatricule())
                        .dateEffet(LocalDate.of(2023, 1, 10))
                        .distinction("Commandeur")
                        .build()
        );

        distinctionHonorifiqueRepository.saveAll(distinctions);
        System.out.println("Seeded " + distinctions.size() + " DistinctionHonorifique entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(distinctionHonorifiqueRepository);
    }
}
