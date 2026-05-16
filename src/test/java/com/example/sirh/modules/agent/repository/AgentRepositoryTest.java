package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.Agent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class AgentRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository repository;

    @Test
    public void shouldSaveAndRetrieveAgent() {
        Agent entity = new Agent();
        entity.setMatricule("12345");
        entity.setNom("Test Nom");
        entity.setPrenom("Test Prenom");
        entity.setCin("CIN123");

        Agent saved = repository.save(entity);
        Optional<Agent> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("12345", retrieved.get().getMatricule());
        assertEquals("Test Nom", retrieved.get().getNom());
    }

    @Test
    public void shouldDeleteAgent() {
        Agent entity = new Agent();
        entity.setMatricule("DEL123");
        entity.setNom("To Delete");

        Agent saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<Agent> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateAgent() {
        Agent entity = new Agent();
        entity.setMatricule("UPD123");
        entity.setNom("Old Nom");

        Agent saved = repository.save(entity);

        saved.setNom("New Nom");
        Agent updated = repository.save(saved);
        Optional<Agent> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("New Nom", retrieved.get().getNom());
    }
}
