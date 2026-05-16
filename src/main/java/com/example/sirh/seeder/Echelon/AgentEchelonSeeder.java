package com.example.sirh.seeder.Echelon;

import com.example.sirh.entity.Echelon.AgentEchelonEntity;
import com.example.sirh.entity.Echelon.EchelonEntity;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.repository.Echelon.AgentEchelonRepository;
import com.example.sirh.repository.Echelon.EchelonRepository;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class AgentEchelonSeeder implements DataSeeder {

    private final AgentEchelonRepository repository;
    private final EchelonRepository echelonRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "agent_echelons";
    }

    @Override
    public void seed() {
        List<EchelonEntity> echelons = echelonRepository.findAll();
        List<Agent> agents = agentRepository.findAll();
        List<AgentEchelonEntity> records = new ArrayList<>();

        if (echelons.isEmpty()) {
            return;
        }

        Random random = new Random();
        
        if (agents.isEmpty()) {
            // Fallback to static generation if agent table is strictly empty
            for (int i = 1; i <= 25; i++) {
                String mat = String.format("MAT-%03d", i);
                EchelonEntity randomEchelon = echelons.get(random.nextInt(echelons.size()));
                records.add(new AgentEchelonEntity(null, mat, randomEchelon));
            }
        } else {
            // Actively diversify agent statuses using real agent data
            for (Agent agent : agents) {
                String matricule = agent.getMatricule();
                if (matricule == null || matricule.isBlank()) continue;
                
                // Assign 1 to 2 random echelons to match the tight echelon/echelle pool
                int historicEchelonsCount = 1 + random.nextInt(2);
                
                for (int i = 0; i < historicEchelonsCount; i++) {
                    EchelonEntity randomEchelon = echelons.get(random.nextInt(echelons.size()));
                    records.add(new AgentEchelonEntity(null, matricule, randomEchelon));
                }
            }
        }

        repository.saveAll(records);
        System.out.println("Seeded " + records.size() + " static AgentEchelonEntity successfully.");
    }

    @Override
    public void clear() {
        repository.deleteAll();
        System.out.println("Cleared AgentEchelonEntity successfully.");
    }
}
