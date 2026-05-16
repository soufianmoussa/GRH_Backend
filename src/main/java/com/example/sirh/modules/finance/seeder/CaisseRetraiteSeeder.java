package com.example.sirh.modules.finance.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.finance.entity.CaisseRetraite;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.finance.repository.CaisseRetraiteRepository;
import com.example.sirh.shared.seeder.DataSeeder;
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
