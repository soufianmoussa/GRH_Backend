package com.example.sirh.modules.agent.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.CoordonneesBancaires;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.repository.CoordonneesBancairesRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CoordonneesBancairesSeeder implements DataSeeder {

    private final CoordonneesBancairesRepository coordonneesBancairesRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "agent_coord_bancaires";
    }

    @Override
    public void seed() {
        if (coordonneesBancairesRepository.count() > 0) {
            System.out.println("CoordonneesBancaires already seeded.");
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        List<CoordonneesBancaires> coords = new ArrayList<>();

        for (Agent agent : agents) {
            String ribBase = String.format("%04d", agent.getId());
            coords.add(CoordonneesBancaires.builder()
                    .agent(agent)
                    .banque("Attijariwafa Bank")
                    .compte("007 780 000" + ribBase)
                    .iban("MA59 007 780 000" + ribBase + " 99")
                    .rib("007780000" + ribBase + "99")
                    .dateOuverture(LocalDate.of(2020, 1, 1))
                    .dateValidite(LocalDate.of(2030, 1, 1))
                    .build());
        }

        coordonneesBancairesRepository.saveAll(coords);
        System.out.println("Seeded " + coords.size() + " CoordonneesBancaires entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(coordonneesBancairesRepository);
    }
}
