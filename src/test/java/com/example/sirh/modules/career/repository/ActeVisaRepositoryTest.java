package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.ActeVisaEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ActeVisaRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private ActeVisaRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveActeVisa() {
        Agent agent = saveAgent("12345");
        ActeVisaEntity entity = new ActeVisaEntity();
        entity.setAgent(agent);
        entity.setActe("TestActe");

        ActeVisaEntity saved = repository.save(entity);
        Optional<ActeVisaEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestActe", retrieved.get().getActe());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteActeVisa() {
        Agent agent = saveAgent("DeleteMe");
        ActeVisaEntity entity = new ActeVisaEntity();
        entity.setAgent(agent);
        entity.setActe("DeleteActe");

        ActeVisaEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<ActeVisaEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateActeVisa() {
        Agent agent = saveAgent("UpdateMe");
        ActeVisaEntity entity = new ActeVisaEntity();
        entity.setAgent(agent);
        entity.setActe("OldActe");

        ActeVisaEntity saved = repository.save(entity);

        saved.setActe("NewActe");
        ActeVisaEntity updated = repository.save(saved);
        Optional<ActeVisaEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewActe", retrieved.get().getActe());
    }
}
