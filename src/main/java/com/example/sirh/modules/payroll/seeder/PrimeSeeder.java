package com.example.sirh.modules.payroll.seeder;

import com.example.sirh.modules.payroll.entity.PrimeExtraBudgEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.payroll.repository.PrimeRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class PrimeSeeder implements DataSeeder {

    private final PrimeRepository primeRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "primes-extra-budg";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            System.err.println("No agents found. Skipper prime seeding.");
            return;
        }

        List<PrimeExtraBudgEntity> primes = new ArrayList<>();
        Random random = new Random(42);

        for (Agent agent : agents) {
            // Assign a random prime to every agent for mocking
            BigDecimal primeBase = BigDecimal.valueOf(random.nextInt(5000) + 1000);
            BigDecimal primeRespo = BigDecimal.valueOf(random.nextInt(2000) + 500);
            BigDecimal primeNet = primeBase.add(primeRespo).multiply(BigDecimal.valueOf(0.8));
            
            primes.add(PrimeExtraBudgEntity.builder()
                    .agent(agent)
                    .codeCentre("C" + random.nextInt(100))
                    .dateDebut(LocalDate.now().minusMonths(random.nextInt(12)))
                    .dateFin(LocalDate.now().plusMonths(random.nextInt(12) + 1))
                    .primeBase(primeBase)
                    .primeResponsabilite(primeRespo)
                    .montantPrimeNette(primeNet)
                    .montantPrimeBrute(primeBase.add(primeRespo))
                    .temoinGeneral(random.nextBoolean() ? "Y" : "N")
                    .primeComplementaire(BigDecimal.ZERO)
                    .primeForfaitaire(BigDecimal.ZERO)
                    .primeFinCarriere(BigDecimal.ZERO)
                    .build());
        }

        primeRepository.saveAll(primes);
        System.out.println("Seeded " + primes.size() + " Primes Extra-Budgétaires successfully.");
    }

    @Override
    public void clear() {
        safeClear(primeRepository);
    }
}
