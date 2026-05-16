package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.entity.AvancementEntity;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class AvancementRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AvancementRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveAvancement() {
        Agent agent = saveAgent("12345");
        AvancementEntity entity = new AvancementEntity();
        entity.setAgent(agent);
        entity.setEchelle("TestEchelle");
        entity.setDateEffet(LocalDate.of(2020, 1, 1));

        AvancementEntity saved = repository.save(entity);
        Optional<AvancementEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestEchelle", retrieved.get().getEchelle());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteAvancement() {
        Agent agent = saveAgent("DeleteMe");
        AvancementEntity entity = new AvancementEntity();
        entity.setAgent(agent);
        entity.setEchelle("ToDelete");

        AvancementEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<AvancementEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateAvancement() {
        Agent agent = saveAgent("UpdateMe");
        AvancementEntity entity = new AvancementEntity();
        entity.setAgent(agent);
        entity.setEchelle("OldEchelle");

        AvancementEntity saved = repository.save(entity);

        saved.setEchelle("NewEchelle");
        AvancementEntity updated = repository.save(saved);
        Optional<AvancementEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewEchelle", retrieved.get().getEchelle());
    }
}
