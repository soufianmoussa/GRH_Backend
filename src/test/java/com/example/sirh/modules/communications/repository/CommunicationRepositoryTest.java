package com.example.sirh.modules.communications.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.communications.entity.CommunicationEntity;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CommunicationRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private CommunicationRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveCommunication() {
        Agent agent = saveAgent("12345");
        CommunicationEntity entity = new CommunicationEntity();
        entity.setAgent(agent);
        entity.setEmail("test@example.com");
        entity.setTelephoneDomicile("123456789");

        CommunicationEntity saved = repository.save(entity);
        Optional<CommunicationEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("test@example.com", retrieved.get().getEmail());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteCommunication() {
        Agent agent = saveAgent("DeleteMe");
        CommunicationEntity entity = new CommunicationEntity();
        entity.setAgent(agent);
        entity.setEmail("delete@example.com");

        CommunicationEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<CommunicationEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateCommunication() {
        Agent agent = saveAgent("UpdateMe");
        CommunicationEntity entity = new CommunicationEntity();
        entity.setAgent(agent);
        entity.setEmail("old@example.com");

        CommunicationEntity saved = repository.save(entity);

        saved.setEmail("new@example.com");
        CommunicationEntity updated = repository.save(saved);
        Optional<CommunicationEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("new@example.com", retrieved.get().getEmail());
    }
}
