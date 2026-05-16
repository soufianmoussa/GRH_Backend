package com.example.sirh.seeder.caisseRetraite;

import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.caisseRetraite.CaisseRetraite;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.caisseRetraite.CaisseRetraiteRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CaisseRetraiteSeeder implements DataSeeder {

    private final CaisseRetraiteRepository caisseRetraiteRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "caisseRetraite";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            System.err.println("Required dependency (Agent) is missing. Please seed agents first.");
            return;
        }

        List<CaisseRetraite> caisses = List.of(
                CaisseRetraite.builder()
                        .matricule(agents.get(0).getMatricule())
                        .dateAffiliation(LocalDate.of(2023, 1, 15))
                        .caisseCotisation("CMR")
                        .numeroAssurance("CMR-54321A")
                        .build(),
                CaisseRetraite.builder()
                        .matricule(agents.get(1).getMatricule())
                        .dateAffiliation(LocalDate.of(2023, 2, 20))
                        .caisseCotisation("RCAR")
                        .numeroAssurance("RCR-98765B")
                        .build(),
                CaisseRetraite.builder()
                        .matricule(agents.get(2).getMatricule())
                        .dateAffiliation(LocalDate.of(2023, 3, 10))
                        .caisseCotisation("CMR")
                        .numeroAssurance("CMR-11223C")
                        .build(),
                CaisseRetraite.builder()
                        .matricule(agents.get(3).getMatricule())
                        .dateAffiliation(LocalDate.of(2023, 4, 5))
                        .caisseCotisation("CNSS")
                        .numeroAssurance("CNS-44556D")
                        .build(),
                CaisseRetraite.builder()
                        .matricule(agents.get(4).getMatricule())
                        .dateAffiliation(LocalDate.of(2023, 5, 12))
                        .caisseCotisation("RCAR")
                        .numeroAssurance("RCR-77889E")
                        .build()
        );

        caisseRetraiteRepository.saveAll(caisses);
        System.out.println("Seeded " + caisses.size() + " CaisseRetraite entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(caisseRetraiteRepository);
    }
}
