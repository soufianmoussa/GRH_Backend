package com.example.sirh.modules.communications.seeder;

import com.example.sirh.modules.communications.entity.CommunicationEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.communications.repository.CommunicationRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CommunicationSeeder implements DataSeeder {

    private final CommunicationRepository communicationRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "communications";
    }

    @Override
    public void seed() {
        if (communicationRepository.count() > 0) {
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            throw new RuntimeException("No agents found for seeding communications");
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

        List<CommunicationEntity> records = List.of(
                new CommunicationEntity(null, a1, LocalDate.of(2010, 1, 1), "agent1@example.com", "0537000001", "0537000011", "0661000001"),
                new CommunicationEntity(null, a2, LocalDate.of(2018, 5, 10), "agent2@example.com", "0537000002", "0537000012", "0661000002"),
                new CommunicationEntity(null, a3, LocalDate.of(2005, 9, 1), "agent3@example.com", "0537000003", "0537000013", "0661000003"),
                new CommunicationEntity(null, a4, LocalDate.of(2012, 3, 10), "agent4@example.com", "0537000004", "0537000014", "0661000004"),
                new CommunicationEntity(null, a5, LocalDate.of(2018, 11, 1), "agent5@example.com", "0537000005", "0537000015", "0661000005"),
                new CommunicationEntity(null, a6, LocalDate.of(2008, 2, 14), "agent6@example.com", "0537000006", "0537000016", "0661000006"),
                new CommunicationEntity(null, a7, LocalDate.of(2014, 7, 7), "agent7@example.com", "0537000007", "0537000017", "0661000007"),
                new CommunicationEntity(null, a8, LocalDate.of(2016, 5, 1), "agent8@example.com", "0537000008", "0537000018", "0661000008"),
                new CommunicationEntity(null, a9, LocalDate.of(2011, 12, 12), "agent9@example.com", "0537000009", "0537000019", "0661000009"),
                new CommunicationEntity(null, a10, LocalDate.of(2019, 4, 1), "agent10@example.com", "0537000010", "0537000020", "0661000010"),
                new CommunicationEntity(null, a11, LocalDate.of(2020, 1, 1), "agent11@example.com", "0537000021", "0537000031", "0661000011"),
                new CommunicationEntity(null, a12, LocalDate.of(2021, 2, 1), "agent12@example.com", "0537000022", "0537000032", "0661000012"),
                new CommunicationEntity(null, a13, LocalDate.of(2022, 3, 1), "agent13@example.com", "0537000023", "0537000033", "0661000013"),
                new CommunicationEntity(null, a14, LocalDate.of(2023, 4, 1), "agent14@example.com", "0537000024", "0537000034", "0661000014"),
                new CommunicationEntity(null, a15, LocalDate.of(2024, 5, 1), "agent15@example.com", "0537000025", "0537000035", "0661000015")
        );

        communicationRepository.saveAll(records);
        System.out.println("Seeded " + records.size() + " Communications successfully.");
    }

    @Override
    public void clear() {
        safeClear(communicationRepository);
    }
}
