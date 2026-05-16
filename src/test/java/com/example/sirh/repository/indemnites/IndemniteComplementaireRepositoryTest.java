package com.example.sirh.modules.payroll.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.payroll.entity.IndemniteComplementaire;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class IndemniteComplementaireRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private IndemniteComplementaireRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveIndemnite() {
        Agent agent = saveAgent("12345");
        IndemniteComplementaire entity = new IndemniteComplementaire();
        entity.setAgent(agent);
        entity.setRubrique("TestRubrique");

        IndemniteComplementaire saved = repository.save(entity);
        Optional<IndemniteComplementaire> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestRubrique", retrieved.get().getRubrique());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteIndemnite() {
        Agent agent = saveAgent("DeleteMe");
        IndemniteComplementaire entity = new IndemniteComplementaire();
        entity.setAgent(agent);
        entity.setRubrique("DeleteRubrique");

        IndemniteComplementaire saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<IndemniteComplementaire> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateIndemnite() {
        Agent agent = saveAgent("UpdateMe");
        IndemniteComplementaire entity = new IndemniteComplementaire();
        entity.setAgent(agent);
        entity.setRubrique("OldRubrique");

        IndemniteComplementaire saved = repository.save(entity);

        saved.setRubrique("NewRubrique");
        IndemniteComplementaire updated = repository.save(saved);
        Optional<IndemniteComplementaire> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewRubrique", retrieved.get().getRubrique());
    }
}
