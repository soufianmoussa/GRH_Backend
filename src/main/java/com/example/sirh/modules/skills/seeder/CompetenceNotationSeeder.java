package com.example.sirh.modules.skills.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.skills.entity.CompetenceEntity;
import com.example.sirh.modules.skills.entity.CompetenceNotationEntity;
import com.example.sirh.modules.skills.enums.NotationEnum;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.skills.repository.CompetenceNotationRepository;
import com.example.sirh.modules.skills.repository.CompetenceRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class CompetenceNotationSeeder implements DataSeeder {

    private final CompetenceNotationRepository competenceNotationRepository;
    private final CompetenceRepository competenceRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "competence-notations";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();
        List<CompetenceEntity> competences = competenceRepository.findAll();
        
        if (agents.isEmpty() || competences.isEmpty()) {
            System.err.println("Required dependencies missing. Please seed agents and competences first.");
            return;
        }

        List<CompetenceNotationEntity> notations = new ArrayList<>();
        Random random = new Random(42); 

        NotationEnum[] enums = NotationEnum.values();

        for (Agent agent : agents) {
            for (CompetenceEntity comp : competences) {
                NotationEnum randomNotation = enums[random.nextInt(enums.length)];
                
                notations.add(CompetenceNotationEntity.builder()
                        .agent(agent)
                        .competence(comp)
                        .notation(randomNotation)
                        .build());
            }
        }

        competenceNotationRepository.saveAll(notations);
        System.out.println("Seeded " + notations.size() + " Competence Notations successfully.");
    }

    @Override
    public void clear() {
        safeClear(competenceNotationRepository);
    }
}
