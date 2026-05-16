package com.example.sirh.seeder.referentielDesCompetences;

import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import com.example.sirh.entity.referentielDesCompetences.CompetenceNotationEntity;
import com.example.sirh.enums.NotationEnum;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.referentielDesCompetences.CompetenceNotationRepository;
import com.example.sirh.repository.referentielDesCompetences.CompetenceRepository;
import com.example.sirh.seeder.DataSeeder;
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
