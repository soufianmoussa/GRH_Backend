package com.example.sirh.modules.career.seeder;

import com.example.sirh.modules.career.entity.AvancementEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.repository.AvancementRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AvancementSeeder implements DataSeeder {

    private final AvancementRepository avancementRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "avancements";
    }

    @Override
    public void seed() {
        if (avancementRepository.count() > 0) {
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            throw new RuntimeException("No agents found for seeding avancements");
        }

        Agent a1 = agents.get(0 % agents.size());
        Agent a2 = agents.get(1 % agents.size());
        Agent a3 = agents.get(2 % agents.size());
        Agent a4 = agents.get(3 % agents.size());
        Agent a5 = agents.get(4 % agents.size());
        Agent a6 = agents.get(5 % agents.size());
        Agent a7 = agents.get(6 % agents.size());
        Agent a8 = agents.get(7 % agents.size());
        Agent a9 = agents.get(8 % agents.size());
        Agent a10 = agents.get(9 % agents.size());
        Agent a11 = agents.get(10 % agents.size());
        Agent a12 = agents.get(11 % agents.size());
        Agent a13 = agents.get(12 % agents.size());
        Agent a14 = agents.get(13 % agents.size());
        Agent a15 = agents.get(14 % agents.size());

        List<AvancementEntity> records = List.of(
                new AvancementEntity(null, a1, LocalDate.of(2023, 1, 1), "Echelle 10", "Echelon 2", "Avancement normal", "5000", "2000", "3000", "1000", "500"),
                new AvancementEntity(null, a2, LocalDate.of(2022, 6, 15), "Echelle 11", "Echelon 4", "Avancement exceptionnel", "6000", "2500", "4000", "1500", "800"),
                new AvancementEntity(null, a3, LocalDate.of(2024, 3, 1), "Echelle 9", "Echelon 1", "Avancement normal", "4000", "1500", "2000", "800", "400"),
                new AvancementEntity(null, a4, LocalDate.of(2021, 1, 1), "Echelle 10", "Echelon 3", "Avancement normal", "5200", "2100", "3100", "1100", "550"),
                new AvancementEntity(null, a5, LocalDate.of(2023, 7, 1), "Echelle 12", "Echelon 5", "Avancement exceptionnel", "7500", "3000", "5000", "2000", "1000"),
                new AvancementEntity(null, a6, LocalDate.of(2020, 10, 15), "Echelle 11", "Echelon 2", "Avancement normal", "5800", "2400", "3800", "1400", "700"),
                new AvancementEntity(null, a7, LocalDate.of(2024, 1, 1), "Echelle 8", "Echelon 4", "Avancement normal", "3500", "1200", "1800", "700", "350"),
                new AvancementEntity(null, a8, LocalDate.of(2022, 12, 1), "Echelle 10", "Echelon 1", "Avancement normal", "4800", "1900", "2800", "900", "450"),
                new AvancementEntity(null, a9, LocalDate.of(2023, 3, 15), "Echelle 11", "Echelon 3", "Avancement exceptionnel", "6200", "2600", "4200", "1600", "900"),
                new AvancementEntity(null, a10, LocalDate.of(2021, 5, 1), "Echelle 9", "Echelon 2", "Avancement normal", "4200", "1600", "2200", "900", "450"),
                new AvancementEntity(null, a11, LocalDate.of(2024, 6, 1), "Echelle 12", "Echelon 1", "Avancement exceptionnel", "7000", "2800", "4800", "1800", "950"),
                new AvancementEntity(null, a12, LocalDate.of(2020, 1, 1), "Echelle 10", "Echelon 4", "Avancement normal", "5500", "2300", "3400", "1300", "650"),
                new AvancementEntity(null, a13, LocalDate.of(2023, 11, 1), "Echelle 11", "Echelon 5", "Avancement normal", "6500", "2800", "4500", "1800", "1000"),
                new AvancementEntity(null, a14, LocalDate.of(2022, 2, 15), "Echelle 8", "Echelon 3", "Avancement normal", "3300", "1100", "1600", "600", "300"),
                new AvancementEntity(null, a15, LocalDate.of(2024, 4, 1), "Echelle 10", "Echelon 2", "Avancement exceptionnel", "5400", "2200", "3300", "1200", "600")
        );

        avancementRepository.saveAll(records);
        System.out.println("Seeded " + records.size() + " Avancements successfully.");
    }

    @Override
    public void clear() {
        safeClear(avancementRepository);
    }
}
