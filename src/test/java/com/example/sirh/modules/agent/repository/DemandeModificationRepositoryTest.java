package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.DemandeModification;
import com.example.sirh.modules.agent.enums.StatutModification;
import com.example.sirh.modules.agent.enums.TypeModification;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class DemandeModificationRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private DemandeModificationRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent agent;

    @BeforeEach
    public void setUp() {
        Agent newAgent = new Agent();
        newAgent.setMatricule("MOD123");
        newAgent.setNom("Nom");
        newAgent.setPrenom("Prenom");
        newAgent.setCin("CIN_MOD");
        agent = agentRepository.save(newAgent);
    }

    @Test
    public void shouldSaveAndRetrieveDemande() {
        DemandeModification entity = new DemandeModification();
        entity.setAgent(agent);
        entity.setType(TypeModification.BANCAIRE);
        entity.setStatut(StatutModification.EN_ATTENTE);
        entity.setDateCreation(LocalDateTime.now());
        entity.setPayload("{}");

        DemandeModification saved = repository.save(entity);
        Optional<DemandeModification> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(TypeModification.BANCAIRE, retrieved.get().getType());
        assertEquals(StatutModification.EN_ATTENTE, retrieved.get().getStatut());
    }

    @Test
    public void shouldDeleteDemande() {
        DemandeModification entity = new DemandeModification();
        entity.setAgent(agent);
        entity.setType(TypeModification.ENFANT);
        entity.setStatut(StatutModification.EN_ATTENTE);
        entity.setDateCreation(LocalDateTime.now());

        DemandeModification saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<DemandeModification> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateDemande() {
        DemandeModification entity = new DemandeModification();
        entity.setAgent(agent);
        entity.setType(TypeModification.ENFANT);
        entity.setStatut(StatutModification.EN_ATTENTE);
        entity.setDateCreation(LocalDateTime.now());

        DemandeModification saved = repository.save(entity);

        saved.setStatut(StatutModification.APPROUVEE);
        DemandeModification updated = repository.save(saved);
        Optional<DemandeModification> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(StatutModification.APPROUVEE, retrieved.get().getStatut());
    }
}
