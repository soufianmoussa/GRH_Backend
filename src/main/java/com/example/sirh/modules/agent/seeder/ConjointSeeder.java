package com.example.sirh.modules.agent.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.Conjoint;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.repository.ConjointRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ConjointSeeder implements DataSeeder {

    private final ConjointRepository conjointRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "agent_conjoint";
    }

    @Override
    public void seed() {
        if (conjointRepository.count() > 0) {
            System.out.println("Conjoints already seeded.");
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        List<Conjoint> conjoints = new ArrayList<>();

        for (int i = 0; i < agents.size(); i++) {
            // Seed conjoint only for agents with id even (meaning they are married)
            Agent agent = agents.get(i);
            if (i % 2 == 0) {
                conjoints.add(Conjoint.builder()
                        .agent(agent)
                        .nom(agent.getSexe().equals("M") ? "Mme " + agent.getNom() : "M " + agent.getNom())
                        .prenom("Conjoint de " + agent.getPrenom())
                        .dateNaissance(agent.getDateNaissance().plusYears(1))
                        .pays("Maroc")
                        .profession("Employé(e)")
                        .cin("CJ" + agent.getId() + "123")
                        .lieu(agent.getVille())
                        .nationalite("Marocaine")
                        .dateSituation(agent.getDateNaissance().plusYears(25))
                        .matricule("MAT_CJ" + agent.getId())
                        .build());
            }
        }

        conjointRepository.saveAll(conjoints);
        System.out.println("Seeded " + conjoints.size() + " Conjoint entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(conjointRepository);
    }
}
