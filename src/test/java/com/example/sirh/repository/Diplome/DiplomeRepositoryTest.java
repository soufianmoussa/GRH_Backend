package com.example.sirh.modules.diplomas.repository;

import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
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
public class DiplomeRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private DiplomeRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveDiplome() {
        Agent agent = saveAgent("12345");
        DiplomeEntity diplome = new DiplomeEntity();
        diplome.setAgent(agent);

        DiplomeEntity savedDiplome = repository.save(diplome);
        Optional<DiplomeEntity> retrievedDiplome = repository.findById(savedDiplome.getId());

        assertTrue(retrievedDiplome.isPresent());
        assertEquals("12345", retrievedDiplome.get().getAgent().getMatricule());
    }

    @Test
    public void shouldDeleteDiplome() {
        Agent agent = saveAgent("DeleteMe");
        DiplomeEntity diplome = new DiplomeEntity();
        diplome.setAgent(agent);

        DiplomeEntity savedDiplome = repository.save(diplome);
        Long id = savedDiplome.getId();

        repository.deleteById(id);
        Optional<DiplomeEntity> deletedDiplome = repository.findById(id);

        assertFalse(deletedDiplome.isPresent());
    }

    @Test
    public void shouldCheckIfExistsByAgentAndNiveauAndSpecialite() {
        Agent agent = saveAgent("TestAgent");
        DiplomeEntity diplome = new DiplomeEntity();
        diplome.setAgent(agent);
        // Note: setting Niveau and Specialite is omitted here for simplicity
        repository.save(diplome);

        boolean exists = repository.existsByAgentIdAndNiveauIdAndSpecialiteId(agent.getId(), null, null);
        assertTrue(exists);
    }
}
