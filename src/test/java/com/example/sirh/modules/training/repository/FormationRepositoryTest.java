package com.example.sirh.modules.training.repository;

import com.example.sirh.modules.training.entity.FormationEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class FormationRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private FormationRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveFormation() {
        Agent agent = saveAgent("12345");
        FormationEntity entity = new FormationEntity();
        entity.setAgent(agent);
        entity.setIntituleFormation("IT Training");

        FormationEntity saved = repository.save(entity);
        Optional<FormationEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("IT Training", retrieved.get().getIntituleFormation());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteFormation() {
        Agent agent = saveAgent("DeleteMe");
        FormationEntity entity = new FormationEntity();
        entity.setAgent(agent);
        entity.setIntituleFormation("To Delete");

        FormationEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<FormationEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldFindByMatriculeOrderByDateDebutDesc() {
        Agent agent = saveAgent("M123");
        FormationEntity f1 = new FormationEntity();
        f1.setAgent(agent);
        f1.setIntituleFormation("Dev");
        repository.save(f1);

        List<FormationEntity> results = repository.findByAgent_MatriculeOrderByDateDebutDesc("M123");

        assertFalse(results.isEmpty());
        assertEquals("Dev", results.get(0).getIntituleFormation());
    }
}
