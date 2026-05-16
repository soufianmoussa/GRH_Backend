package com.example.sirh.modules.leave.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.entity.CongeMaternite;
import com.example.sirh.modules.leave.enums.CategorieNaissance;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.leave.repository.CongeMaterniteRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CongeMaterniteSeeder implements DataSeeder {

    private final CongeMaterniteRepository congeMaterniteRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "conges_maternite";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            throw new RuntimeException("No agents found for seeding");
        }

        Agent agent1 = agents.get(0 % agents.size());
        Agent agent2 = agents.get(1 % agents.size());
        Agent agent3 = agents.get(2 % agents.size());
        Agent agent4 = agents.get(3 % agents.size());
        Agent agent5 = agents.get(4 % agents.size());

        List<CongeMaternite> records = List.of(
                new CongeMaternite(null, agent1, LocalDate.of(2022, 2, 1), LocalDate.of(2022, 5, 1), LocalDate.of(2022, 1, 15), LocalDate.of(2022, 3, 1), LocalDate.of(2022, 2, 28), LocalDate.of(2022, 3, 5), CategorieNaissance.NORMALE),
                new CongeMaternite(null, agent2, LocalDate.of(2022, 8, 10), LocalDate.of(2022, 11, 10), LocalDate.of(2022, 8, 1), LocalDate.of(2022, 9, 15), LocalDate.of(2022, 9, 12), LocalDate.of(2022, 9, 20), CategorieNaissance.CESARIENNE),
                new CongeMaternite(null, agent3, LocalDate.of(2023, 1, 10), LocalDate.of(2023, 4, 10), LocalDate.of(2023, 1, 5), LocalDate.of(2023, 2, 10), LocalDate.of(2023, 2, 8), LocalDate.of(2023, 2, 15), CategorieNaissance.MULTIPLE),
                new CongeMaternite(null, agent4, LocalDate.of(2023, 5, 5), LocalDate.of(2023, 8, 5), LocalDate.of(2023, 5, 1), LocalDate.of(2023, 6, 10), LocalDate.of(2023, 6, 5), LocalDate.of(2023, 6, 12), CategorieNaissance.PREMATUREE),
                new CongeMaternite(null, agent5, LocalDate.of(2023, 11, 15), LocalDate.of(2024, 2, 15), LocalDate.of(2023, 11, 10), LocalDate.of(2023, 12, 20), LocalDate.of(2023, 12, 18), LocalDate.of(2023, 12, 25), CategorieNaissance.NORMALE),
                new CongeMaternite(null, agent1, LocalDate.of(2024, 3, 1), LocalDate.of(2024, 6, 1), LocalDate.of(2024, 2, 20), LocalDate.of(2024, 4, 5), LocalDate.of(2024, 4, 2), LocalDate.of(2024, 4, 10), CategorieNaissance.CESARIENNE),
                new CongeMaternite(null, agent2, LocalDate.of(2024, 7, 10), LocalDate.of(2024, 10, 10), LocalDate.of(2024, 7, 5), LocalDate.of(2024, 8, 15), LocalDate.of(2024, 8, 10), LocalDate.of(2024, 8, 20), CategorieNaissance.MULTIPLE),
                new CongeMaternite(null, agent3, LocalDate.of(2024, 10, 20), LocalDate.of(2025, 1, 20), LocalDate.of(2024, 10, 15), LocalDate.of(2024, 11, 25), LocalDate.of(2024, 11, 22), LocalDate.of(2024, 11, 30), CategorieNaissance.PREMATUREE),
                new CongeMaternite(null, agent4, LocalDate.of(2025, 1, 5), LocalDate.of(2025, 4, 5), LocalDate.of(2025, 1, 1), LocalDate.of(2025, 2, 10), LocalDate.of(2025, 2, 8), LocalDate.of(2025, 2, 15), CategorieNaissance.NORMALE),
                new CongeMaternite(null, agent5, LocalDate.of(2025, 5, 10), LocalDate.of(2025, 8, 10), LocalDate.of(2025, 5, 5), LocalDate.of(2025, 6, 15), LocalDate.of(2025, 6, 12), LocalDate.of(2025, 6, 20), CategorieNaissance.CESARIENNE)
        );

        congeMaterniteRepository.saveAll(records);
        System.out.println("Seeded " + records.size() + " static CongeMaternite successfully.");
    }

    @Override
    public void clear() {
        congeMaterniteRepository.deleteAll();
        System.out.println("Cleared CongeMaternite successfully.");
    }
}
