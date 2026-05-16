package com.example.sirh.seeder.agent;

import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.agent.CoordonneesProfessionnelles;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.agent.CoordonneesProfessionnellesRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CoordonneesProfessionnellesSeeder implements DataSeeder {

    private final CoordonneesProfessionnellesRepository coordonneesProfessionnellesRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "agent_coord_pro";
    }

    @Override
    public void seed() {
        if (coordonneesProfessionnellesRepository.count() > 0) {
            System.out.println("CoordonneesProfessionnelles already seeded.");
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        List<CoordonneesProfessionnelles> coords = new ArrayList<>();

        for (Agent agent : agents) {
            String email = agent.getPrenom().toLowerCase() + "." + agent.getNom().toLowerCase() + "@ministere.gov.ma";
            email = email.replaceAll("\\s+", ""); // remove spaces

            coords.add(CoordonneesProfessionnelles.builder()
                    .agent(agent)
                    .emailPro(email)
                    .telFixe("0537000" + String.format("%02d", agent.getId()))
                    .telPortable("0661000" + String.format("%02d", agent.getId()))
                    .bureau("Bureau " + agent.getId())
                    .build());
        }

        coordonneesProfessionnellesRepository.saveAll(coords);
        System.out.println("Seeded " + coords.size() + " CoordonneesProfessionnelles entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(coordonneesProfessionnellesRepository);
    }
}
