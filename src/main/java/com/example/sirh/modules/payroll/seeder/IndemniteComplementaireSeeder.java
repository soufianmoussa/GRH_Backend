package com.example.sirh.modules.payroll.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.payroll.entity.IndemniteComplementaire;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.payroll.repository.IndemniteComplementaireRepository;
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
public class IndemniteComplementaireSeeder implements DataSeeder {

    private final IndemniteComplementaireRepository repository;
    private final AgentRepository agentRepository;

    @Override
    public void seed() {
        if (repository.count() > 0) {
            log.info("IndemniteComplementaire seeding skipped (data already exists).");
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            log.warn("No agents found. Skipping IndemniteComplementaire seeding.");
            return;
        }

        List<IndemniteComplementaire> records = new ArrayList<>();
        Random random = new Random();
        List<String> rubriques = List.of("Prime de rendement", "Indemnité de déplacement", "Prime exceptionnelle", "Heures supplémentaires", "Indemnité kilométrique");
        List<String> unites = List.of("Jour", "Heure", "Forfait", "Mois");

        for (Agent agent : agents) {
            // Give each agent an 80% chance to have complementary indemnities
            if (random.nextInt(100) < 80) {
                int count = 3 + random.nextInt(4); // 3 to 6 indemnities
                for (int i = 0; i < count; i++) {
                    IndemniteComplementaire ic = new IndemniteComplementaire();
                    ic.setAgent(agent);
                    ic.setRubrique(rubriques.get(random.nextInt(rubriques.size())));
                    ic.setMontantRubrique(500 + random.nextDouble() * 2000);
                    ic.setNombre(1 + random.nextInt(10));
                    ic.setUniteTempsMesure(unites.get(random.nextInt(unites.size())));
                    ic.setDateOrigine(LocalDate.now().minusDays(random.nextInt(365 * 2)));
                    records.add(ic);
                }
            }
        }

        repository.saveAll(records);
        log.info("Seeded {} indemnities complementaires.", records.size());
    }

    @Override
    public void clear() {
        repository.deleteAll();
        log.info("Cleared indemnities complementaires.");
    }

    @Override
    public String getComponentName() {
        return "indemnites-complementaires";
    }
}
