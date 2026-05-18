package com.example.sirh.modules.leave.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.entity.AccidentMaladie;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.leave.repository.AccidentMaladieRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AccidentMaladieSeeder implements DataSeeder {

    private final AccidentMaladieRepository accidentMaladieRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "accidents_maladie";
    }

    @Override
    public void seed() {
        Agent agent = agentRepository.findAll().stream().findFirst().orElseThrow(() -> new RuntimeException("No agent found for seeding"));

        List<AccidentMaladie> records = List.of(
                new AccidentMaladie(null, agent, "Maladie Professionnelle", "2023-01-10", "2023-01-20", "2023-01-11", "Avec hospitalisation", "CNS-001", "2023-01-15", "2023-01-25"),
                new AccidentMaladie(null, agent, "Accident de Travail", "2023-05-05", "2023-05-15", "2023-05-06", "Sans hospitalisation", "CNS-002", "2023-05-10", "2023-05-20"),
                new AccidentMaladie(null, agent, "Maladie Ordinaire", "2023-11-01", "2023-11-05", "2023-11-02", "Repos prescrit", "CNS-003", "2023-11-03", "2023-11-06"),
                new AccidentMaladie(null, agent, "Accident de Trajet", "2024-02-14", "2024-02-28", "2024-02-15", "Avec hospitalisation", "CNS-004", "2024-02-20", "2024-03-01"),
                new AccidentMaladie(null, agent, "Maladie Longue Durée", "2024-03-10", "2024-09-10", "2024-03-12", "Prolongation requise", "CNS-005", "2024-03-15", "2024-03-25"),
                new AccidentMaladie(null, agent, "Maladie Professionnelle", "2024-04-01", "2024-04-10", "2024-04-02", "Soins intensifs", "CNS-006", "2024-04-05", "2024-04-15"),
                new AccidentMaladie(null, agent, "Accident de Travail", "2024-05-20", "2024-05-30", "2024-05-21", "Sans hospitalisation", "CNS-007", "2024-05-25", "2024-06-05"),
                new AccidentMaladie(null, agent, "Maladie Ordinaire", "2024-06-15", "2024-06-20", "2024-06-16", "Repos à domicile", "CNS-008", "2024-06-18", "2024-06-22"),
                new AccidentMaladie(null, agent, "Accident de Trajet", "2024-07-02", "2024-07-16", "2024-07-03", "Intervention chirurgicale", "CNS-009", "2024-07-10", "2024-07-20"),
                new AccidentMaladie(null, agent, "Maladie Longue Durée", "2024-08-01", "2025-02-01", "2024-08-05", "Suivi continu", "CNS-010", "2024-08-15", "2024-08-25")
        );

        accidentMaladieRepository.saveAll(records);
        System.out.println("Seeded " + records.size() + " static AccidentMaladie successfully.");
    }

    @Override
    public void clear() {
        accidentMaladieRepository.deleteAll();
        System.out.println("Cleared AccidentMaladie successfully.");
    }
}
