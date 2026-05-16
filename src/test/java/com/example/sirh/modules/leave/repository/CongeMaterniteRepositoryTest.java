package com.example.sirh.modules.leave.repository;

import com.example.sirh.modules.leave.entity.CongeMaternite;
import com.example.sirh.modules.agent.entity.Agent;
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
public class CongeMaterniteRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private CongeMaterniteRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveCongeMaternite() {
        Agent agent = saveAgent("12345");
        CongeMaternite entity = new CongeMaternite();
        entity.setAgent(agent);
        entity.setDateDebut(LocalDate.of(2025, 1, 1));

        CongeMaternite saved = repository.save(entity);
        Optional<CongeMaternite> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(LocalDate.of(2025, 1, 1), retrieved.get().getDateDebut());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteCongeMaternite() {
        Agent agent = saveAgent("DeleteMe");
        CongeMaternite entity = new CongeMaternite();
        entity.setAgent(agent);
        entity.setDateDebut(LocalDate.of(2025, 1, 1));

        CongeMaternite saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<CongeMaternite> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateCongeMaternite() {
        Agent agent = saveAgent("UpdateMe");
        CongeMaternite entity = new CongeMaternite();
        entity.setAgent(agent);
        entity.setDateDebut(LocalDate.of(2025, 1, 1));

        CongeMaternite saved = repository.save(entity);

        saved.setDateDebut(LocalDate.of(2025, 2, 1));
        CongeMaternite updated = repository.save(saved);
        Optional<CongeMaternite> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(LocalDate.of(2025, 2, 1), retrieved.get().getDateDebut());
    }
}
