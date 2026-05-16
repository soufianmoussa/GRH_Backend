package com.example.sirh.modules.payroll.repository;

import com.example.sirh.modules.payroll.entity.PrimeExtraBudgEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class PrimeRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private PrimeRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrievePrime() {
        Agent agent = saveAgent("12345");
        PrimeExtraBudgEntity prime = new PrimeExtraBudgEntity();
        prime.setAgent(agent);
        prime.setPrimeBase(new BigDecimal("1000.00"));

        PrimeExtraBudgEntity savedPrime = repository.save(prime);
        Optional<PrimeExtraBudgEntity> retrievedPrime = repository.findById(savedPrime.getId());

        assertTrue(retrievedPrime.isPresent());
        assertEquals(new BigDecimal("1000.00"), retrievedPrime.get().getPrimeBase());
        assertEquals("12345", retrievedPrime.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeletePrime() {
        Agent agent = saveAgent("DeleteMe");
        PrimeExtraBudgEntity prime = new PrimeExtraBudgEntity();
        prime.setAgent(agent);
        prime.setPrimeBase(new BigDecimal("500.00"));

        PrimeExtraBudgEntity savedPrime = repository.save(prime);
        Long id = savedPrime.getId();

        repository.deleteById(id);
        Optional<PrimeExtraBudgEntity> deletedPrime = repository.findById(id);

        assertFalse(deletedPrime.isPresent());
    }

    @Test
    public void shouldUpdatePrime() {
        Agent agent = saveAgent("UpdateMe");
        PrimeExtraBudgEntity prime = new PrimeExtraBudgEntity();
        prime.setAgent(agent);
        prime.setPrimeBase(new BigDecimal("1000.00"));

        PrimeExtraBudgEntity savedPrime = repository.save(prime);

        savedPrime.setPrimeBase(new BigDecimal("2000.00"));
        PrimeExtraBudgEntity updatedPrime = repository.save(savedPrime);
        Optional<PrimeExtraBudgEntity> retrievedPrime = repository.findById(updatedPrime.getId());

        assertTrue(retrievedPrime.isPresent());
        assertEquals(new BigDecimal("2000.00"), retrievedPrime.get().getPrimeBase());
    }
}
