package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.organization.enums.StatutAffectation;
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
public class AffectationAgentPosteRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AffectationAgentPosteRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private PosteRepository posteRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    private PosteEntity savePoste(String libelle) {
        PosteEntity poste = new PosteEntity();
        poste.setLibelleDuPoste(libelle);
        poste.setCodeCourt("TEST"); // Required by schema constraint
        return posteRepository.save(poste);
    }

    @Test
    public void shouldSaveAndRetrieveAffectation() {
        Agent agent = saveAgent("12345");
        PosteEntity poste = savePoste("Directeur");
        AffectationAgentPosteEntity entity = new AffectationAgentPosteEntity();
        entity.setAgent(agent);
        entity.setPoste(poste);
        entity.setDateDebut(LocalDate.of(2023, 1, 1));
        entity.setMotif("Test Motif");
        entity.setStatut(StatutAffectation.ACTIVE);

        AffectationAgentPosteEntity saved = repository.save(entity);
        Optional<AffectationAgentPosteEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Test Motif", retrieved.get().getMotif());
        assertEquals(StatutAffectation.ACTIVE, retrieved.get().getStatut());
        assertEquals("12345", retrieved.get().getAgent().getMatricule());
        assertEquals("Directeur", retrieved.get().getPoste().getLibelleDuPoste());
    }

    @Test
    public void shouldDeleteAffectation() {
        Agent agent = saveAgent("DeleteMe");
        PosteEntity poste = savePoste("ToDelete");
        AffectationAgentPosteEntity entity = new AffectationAgentPosteEntity();
        entity.setAgent(agent);
        entity.setPoste(poste);
        entity.setDateDebut(LocalDate.of(2023, 1, 1));
        entity.setStatut(StatutAffectation.ACTIVE);

        AffectationAgentPosteEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<AffectationAgentPosteEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateAffectation() {
        Agent agent = saveAgent("UpdateMe");
        PosteEntity poste = savePoste("OldPoste");
        AffectationAgentPosteEntity entity = new AffectationAgentPosteEntity();
        entity.setAgent(agent);
        entity.setPoste(poste);
        entity.setDateDebut(LocalDate.of(2023, 1, 1));
        entity.setMotif("Old Motif");
        entity.setStatut(StatutAffectation.ACTIVE);

        AffectationAgentPosteEntity saved = repository.save(entity);

        saved.setMotif("New Motif");
        AffectationAgentPosteEntity updated = repository.save(saved);
        Optional<AffectationAgentPosteEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("New Motif", retrieved.get().getMotif());
    }
}
