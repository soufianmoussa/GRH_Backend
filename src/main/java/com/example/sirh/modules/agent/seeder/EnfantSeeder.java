package com.example.sirh.modules.agent.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.Enfant;
import com.example.sirh.modules.agent.enums.SituationFamiliale;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.repository.EnfantRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class EnfantSeeder implements DataSeeder {

    private final EnfantRepository enfantRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "agent_enfant";
    }

    @Override
    public void seed() {
        if (enfantRepository.count() > 0) {
            System.out.println("Enfants already seeded.");
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        List<Enfant> enfants = new ArrayList<>();

        for (Agent agent : agents) {
            if (agent.getNumEnfant() != null && agent.getNumEnfant() > 0) {
                for (int i = 1; i <= agent.getNumEnfant(); i++) {
                    enfants.add(Enfant.builder()
                            .agent(agent)
                            .nom(agent.getNom())
                            .prenom("Enfant" + i + " de " + agent.getPrenom())
                            .dateNaissance(agent.getDateNaissance().plusYears(25 + i)) // realistic age
                            .sexe(i % 2 == 0 ? "F" : "M")
                            .situation(SituationFamiliale.C) // célibataire (child)
                            .niveauScolaire(i % 2 == 0 ? "Collège" : "Primaire")
                            .build());
                }
            }
        }

        enfantRepository.saveAll(enfants);
        System.out.println("Seeded " + enfants.size() + " Enfant entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(enfantRepository);
    }
}
