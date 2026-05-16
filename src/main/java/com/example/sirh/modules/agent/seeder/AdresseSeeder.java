package com.example.sirh.modules.agent.seeder;

import com.example.sirh.modules.agent.entity.Adresse;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.enums.TypeAdresse;
import com.example.sirh.modules.agent.repository.AdresseRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AdresseSeeder implements DataSeeder {

    private final AdresseRepository adresseRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "agent_adresse";
    }

    @Override
    public void seed() {
        if (adresseRepository.count() > 0) {
            System.out.println("Adresses already seeded.");
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        List<Adresse> adresses = new ArrayList<>();

        for (Agent agent : agents) {
            adresses.add(Adresse.builder()
                    .agent(agent)
                    .type(TypeAdresse.PRINCIPALE)
                    .adresse(agent.getAdresse()) // use the address from the agent itself
                    .codePostal(agent.getCodePostal())
                    .localite("Centre Ville")
                    .ville(agent.getVille())
                    .pays("Maroc")
                    .telephone("060000" + agent.getId() + "00")
                    .build());
        }

        adresseRepository.saveAll(adresses);
        System.out.println("Seeded " + adresses.size() + " Adresse entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(adresseRepository);
    }
}
