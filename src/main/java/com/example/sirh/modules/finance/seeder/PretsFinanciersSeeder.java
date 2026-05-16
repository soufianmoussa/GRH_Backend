package com.example.sirh.modules.finance.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.finance.entity.PretFinancierEntity;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.finance.repository.PretFinancierRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PretsFinanciersSeeder implements DataSeeder {

    private final PretFinancierRepository pretFinancierRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "prets_financiers";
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

        List<PretFinancierEntity> records = List.of(
                new PretFinancierEntity(null, agent1, "Prêt Voiture", "Avec intérêts", "DOS-001", LocalDate.of(2023, 1, 15), LocalDate.of(2025, 1, 15), new BigDecimal("50000"), new BigDecimal("2000"), new BigDecimal("3.5")),
                new PretFinancierEntity(null, agent2, "Prêt Logement", "Sans intérêts", "DOS-002", LocalDate.of(2022, 6, 10), LocalDate.of(2027, 6, 10), new BigDecimal("120000"), new BigDecimal("2000"), new BigDecimal("0")),
                new PretFinancierEntity(null, agent3, "Avance sur salaire", "Court terme", "DOS-003", LocalDate.of(2024, 2, 1), LocalDate.of(2024, 8, 1), new BigDecimal("10000"), new BigDecimal("1666.67"), new BigDecimal("0")),
                new PretFinancierEntity(null, agent4, "Prêt Consommation", "Avec intérêts", "DOS-004", LocalDate.of(2023, 11, 20), LocalDate.of(2024, 11, 20), new BigDecimal("15000"), new BigDecimal("1250"), new BigDecimal("4.2")),
                new PretFinancierEntity(null, agent5, "Prêt Voiture", "Avec intérêts", "DOS-005", LocalDate.of(2024, 5, 5), LocalDate.of(2028, 5, 5), new BigDecimal("80000"), new BigDecimal("1600"), new BigDecimal("5.0"))
        );

        pretFinancierRepository.saveAll(records);
        System.out.println("Seeded " + records.size() + " PretsFinanciers successfully.");
    }

    @Override
    public void clear() {
        pretFinancierRepository.deleteAll();
        System.out.println("Cleared PretsFinanciers successfully.");
    }
}
