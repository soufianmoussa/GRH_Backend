package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.ServiceAnterieurEntity;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ServiceAnterieurRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private ServiceAnterieurRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveServiceAnterieur() {
        Agent agent = saveAgent("12345");
        ServiceAnterieurEntity entity = new ServiceAnterieurEntity();
        entity.setAgent(agent);
        entity.setLocalite("TestLoc");
        entity.setActivite("TestAct");

        ServiceAnterieurEntity saved = repository.save(entity);
        Optional<ServiceAnterieurEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestLoc", retrieved.get().getLocalite());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteServiceAnterieur() {
        Agent agent = saveAgent("DeleteMe");
        ServiceAnterieurEntity entity = new ServiceAnterieurEntity();
        entity.setAgent(agent);
        entity.setLocalite("ToDel");

        ServiceAnterieurEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<ServiceAnterieurEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateServiceAnterieur() {
        Agent agent = saveAgent("UpdateMe");
        ServiceAnterieurEntity entity = new ServiceAnterieurEntity();
        entity.setAgent(agent);
        entity.setLocalite("OldLoc");

        ServiceAnterieurEntity saved = repository.save(entity);

        saved.setLocalite("NewLoc");
        ServiceAnterieurEntity updated = repository.save(saved);
        Optional<ServiceAnterieurEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewLoc", retrieved.get().getLocalite());
    }
}
