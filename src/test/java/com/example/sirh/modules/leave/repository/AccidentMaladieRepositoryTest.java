package com.example.sirh.modules.leave.repository;

import com.example.sirh.modules.leave.entity.AccidentMaladie;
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
public class AccidentMaladieRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AccidentMaladieRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveAccidentMaladie() {
        Agent agent = saveAgent("12345");
        AccidentMaladie entity = new AccidentMaladie();
        entity.setAgent(agent);
        entity.setCategorieMaladie("TestMaladie");

        AccidentMaladie saved = repository.save(entity);
        Optional<AccidentMaladie> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestMaladie", retrieved.get().getCategorieMaladie());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteAccidentMaladie() {
        Agent agent = saveAgent("DeleteMe");
        AccidentMaladie entity = new AccidentMaladie();
        entity.setAgent(agent);
        entity.setCategorieMaladie("DeleteMaladie");

        AccidentMaladie saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<AccidentMaladie> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateAccidentMaladie() {
        Agent agent = saveAgent("UpdateMe");
        AccidentMaladie entity = new AccidentMaladie();
        entity.setAgent(agent);
        entity.setCategorieMaladie("OldMaladie");

        AccidentMaladie saved = repository.save(entity);

        saved.setCategorieMaladie("NewMaladie");
        AccidentMaladie updated = repository.save(saved);
        Optional<AccidentMaladie> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewMaladie", retrieved.get().getCategorieMaladie());
    }
}
