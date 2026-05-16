package com.example.sirh.modules.leave.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.entity.DemandeCongeEntity;
import com.example.sirh.modules.leave.enums.LeaveStatus;
import com.example.sirh.modules.leave.enums.LeaveType;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class DemandeCongeRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private DemandeCongeRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent agent;

    @BeforeEach
    public void setUp() {
        Agent newAgent = new Agent();
        newAgent.setMatricule("CONGE123");
        newAgent.setNom("Nom");
        newAgent.setPrenom("Prenom");
        newAgent.setCin("CIN_CONGE");
        agent = agentRepository.save(newAgent);
    }

    @Test
    public void shouldSaveAndRetrieveDemandeConge() {
        DemandeCongeEntity entity = new DemandeCongeEntity();
        entity.setAgent(agent);
        entity.setType(LeaveType.ANNUEL);
        entity.setStatut(LeaveStatus.EN_ATTENTE);
        entity.setDateDebut(LocalDate.of(2024, 1, 1));
        entity.setDateFin(LocalDate.of(2024, 1, 5));
        entity.setDuree(5);

        DemandeCongeEntity saved = repository.save(entity);
        Optional<DemandeCongeEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(LeaveType.ANNUEL, retrieved.get().getType());
        assertEquals(LeaveStatus.EN_ATTENTE, retrieved.get().getStatut());
    }

    @Test
    public void shouldDeleteDemandeConge() {
        DemandeCongeEntity entity = new DemandeCongeEntity();
        entity.setAgent(agent);
        entity.setType(LeaveType.EXCEPTIONNEL);
        entity.setStatut(LeaveStatus.EN_ATTENTE);
        entity.setDateDebut(LocalDate.of(2024, 1, 1));
        entity.setDateFin(LocalDate.of(2024, 1, 5));
        entity.setDuree(5);

        DemandeCongeEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<DemandeCongeEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateDemandeConge() {
        DemandeCongeEntity entity = new DemandeCongeEntity();
        entity.setAgent(agent);
        entity.setType(LeaveType.MALADIE);
        entity.setStatut(LeaveStatus.EN_ATTENTE);
        entity.setDateDebut(LocalDate.of(2024, 1, 1));
        entity.setDateFin(LocalDate.of(2024, 1, 5));
        entity.setDuree(5);

        DemandeCongeEntity saved = repository.save(entity);

        saved.setStatut(LeaveStatus.APPROUVEE);
        DemandeCongeEntity updated = repository.save(saved);
        Optional<DemandeCongeEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(LeaveStatus.APPROUVEE, retrieved.get().getStatut());
    }
}
