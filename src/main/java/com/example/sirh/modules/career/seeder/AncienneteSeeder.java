package com.example.sirh.modules.career.seeder;

import com.example.sirh.modules.career.entity.AncienneteEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.repository.AncienneteRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AncienneteSeeder implements DataSeeder {

    private final AncienneteRepository ancienneteRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "anciennetes";
    }

    @Override
    public void seed() {
        if (ancienneteRepository.count() > 0) {
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            throw new RuntimeException("No agents found for seeding anciennetes");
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

        List<AncienneteEntity> records = List.of(
                new AncienneteEntity(null, a1, LocalDate.of(2010, 1, 1), LocalDate.of(2012, 5, 15), LocalDate.of(2015, 3, 10), LocalDate.of(2020, 1, 1)),
                new AncienneteEntity(null, a2, LocalDate.of(2015, 6, 20), LocalDate.of(2017, 8, 1), LocalDate.of(2019, 12, 5), LocalDate.of(2022, 6, 1)),
                new AncienneteEntity(null, a3, LocalDate.of(2005, 9, 1), LocalDate.of(2008, 1, 1), LocalDate.of(2012, 9, 1), LocalDate.of(2018, 9, 1)),
                new AncienneteEntity(null, a4, LocalDate.of(2012, 3, 10), LocalDate.of(2014, 4, 1), LocalDate.of(2017, 5, 20), LocalDate.of(2021, 10, 1)),
                new AncienneteEntity(null, a5, LocalDate.of(2018, 11, 1), LocalDate.of(2019, 1, 1), LocalDate.of(2020, 1, 1), LocalDate.of(2023, 2, 15)),
                new AncienneteEntity(null, a6, LocalDate.of(2008, 2, 14), LocalDate.of(2010, 10, 10), LocalDate.of(2013, 6, 1), LocalDate.of(2016, 12, 1)),
                new AncienneteEntity(null, a7, LocalDate.of(2014, 7, 7), LocalDate.of(2016, 9, 1), LocalDate.of(2018, 11, 1), LocalDate.of(2022, 1, 1)),
                new AncienneteEntity(null, a8, LocalDate.of(2016, 5, 1), LocalDate.of(2018, 2, 1), LocalDate.of(2020, 3, 1), LocalDate.of(2024, 5, 1)),
                new AncienneteEntity(null, a9, LocalDate.of(2011, 12, 12), LocalDate.of(2013, 12, 12), LocalDate.of(2015, 12, 12), LocalDate.of(2019, 12, 12)),
                new AncienneteEntity(null, a10, LocalDate.of(2019, 4, 1), LocalDate.of(2020, 5, 1), LocalDate.of(2021, 6, 1), LocalDate.of(2024, 7, 1))
        );

        ancienneteRepository.saveAll(records);
        System.out.println("Seeded " + records.size() + " Anciennetes successfully.");
    }

    @Override
    public void clear() {
        safeClear(ancienneteRepository);
    }
}
