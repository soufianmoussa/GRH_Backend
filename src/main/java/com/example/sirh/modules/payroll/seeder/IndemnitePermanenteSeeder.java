package com.example.sirh.modules.payroll.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.payroll.entity.IndemnitePermanente;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.payroll.repository.IndemnitePermanenteRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class IndemnitePermanenteSeeder implements DataSeeder {

    private final IndemnitePermanenteRepository repository;
    private final AgentRepository agentRepository;

    @Override
    public void seed() {
        if (repository.count() > 0) {
            log.info("IndemnitePermanente seeding skipped (data already exists).");
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            log.warn("No agents found. Skipping IndemnitePermanente seeding.");
            return;
        }

        List<IndemnitePermanente> records = new ArrayList<>();
        Random random = new Random();
        List<String> rubriques = List.of("Indemnité de résidence", "Indemnité de logement", "Indemnité de sujétion", "Indemnité d'encadrement", "Indemnité de responsabilité");

        for (Agent agent : agents) {
            // Give each agent a 50% chance to have a permanent indemnity
            if (random.nextInt(100) < 50) {
                int count = 1 + random.nextInt(2); // 1 or 2 indemnities
                for (int i = 0; i < count; i++) {
                    IndemnitePermanente ip = new IndemnitePermanente();
                    ip.setAgent(agent);
                    ip.setRubrique(rubriques.get(random.nextInt(rubriques.size())));
                    ip.setMontantRubrique(1000 + random.nextDouble() * 4000);
                    ip.setNombreTaux(10 + random.nextInt(90));
                    ip.setUniteTempsMesure("Mois");
                    
                    LocalDate debut = LocalDate.now().minusDays(100 + random.nextInt(1000));
                    ip.setDateDebutAttribution(debut);
                    // 50% chance it's still ongoing (fin is years away), 50% chance it ended
                    if (random.nextBoolean()) {
                        ip.setDateFinAttribution(LocalDate.now().plusDays(365 * 3));
                    } else {
                        ip.setDateFinAttribution(debut.plusDays(30 + random.nextInt(365)));
                    }
                    records.add(ip);
                }
            }
        }

        repository.saveAll(records);
        log.info("Seeded {} indemnities permanentes.", records.size());
    }

    @Override
    public void clear() {
        repository.deleteAll();
        log.info("Cleared indemnities permanentes.");
    }

    @Override
    public String getComponentName() {
        return "indemnites-permanentes";
    }
}
