package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.entity.AncienneteEntity;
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
public class AncienneteRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AncienneteRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveAnciennete() {
        Agent agent = saveAgent("12345");
        AncienneteEntity entity = new AncienneteEntity();
        entity.setAgent(agent);
        entity.setAdmin(LocalDate.of(2020, 1, 1));
        entity.setCadre(LocalDate.of(2021, 1, 1));

        AncienneteEntity saved = repository.save(entity);
        Optional<AncienneteEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(LocalDate.of(2020, 1, 1), retrieved.get().getAdmin());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteAnciennete() {
        Agent agent = saveAgent("DeleteMe");
        AncienneteEntity entity = new AncienneteEntity();
        entity.setAgent(agent);
        entity.setAdmin(LocalDate.of(2020, 1, 1));

        AncienneteEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<AncienneteEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateAnciennete() {
        Agent agent = saveAgent("UpdateMe");
        AncienneteEntity entity = new AncienneteEntity();
        entity.setAgent(agent);
        entity.setAdmin(LocalDate.of(2020, 1, 1));

        AncienneteEntity saved = repository.save(entity);

        saved.setAdmin(LocalDate.of(2022, 1, 1));
        AncienneteEntity updated = repository.save(saved);
        Optional<AncienneteEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(LocalDate.of(2022, 1, 1), retrieved.get().getAdmin());
    }
}
