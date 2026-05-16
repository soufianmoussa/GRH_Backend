package com.example.sirh.modules.finance.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.finance.entity.PretFinancierEntity;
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
public class PretFinancierRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private PretFinancierRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrievePretFinancier() {
        Agent agent = saveAgent("12345");
        PretFinancierEntity entity = new PretFinancierEntity();
        entity.setAgent(agent);
        entity.setTypePret("TestType");
        entity.setMontant(BigDecimal.valueOf(5000));

        PretFinancierEntity saved = repository.save(entity);
        Optional<PretFinancierEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestType", retrieved.get().getTypePret());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
        assertEquals(0, BigDecimal.valueOf(5000).compareTo(retrieved.get().getMontant()));
    }

    @Test
    public void shouldDeletePretFinancier() {
        Agent agent = saveAgent("DeleteMe");
        PretFinancierEntity entity = new PretFinancierEntity();
        entity.setAgent(agent);
        entity.setTypePret("ToDelete");

        PretFinancierEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<PretFinancierEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdatePretFinancier() {
        Agent agent = saveAgent("UpdateMe");
        PretFinancierEntity entity = new PretFinancierEntity();
        entity.setAgent(agent);
        entity.setTypePret("OldType");

        PretFinancierEntity saved = repository.save(entity);

        saved.setTypePret("NewType");
        PretFinancierEntity updated = repository.save(saved);
        Optional<PretFinancierEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewType", retrieved.get().getTypePret());
    }
}
