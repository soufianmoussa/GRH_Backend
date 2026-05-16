package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.entity.ResponsableUniteEntity;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ResponsableUniteRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private ResponsableUniteRepository responsableUniteRepository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private UniteStructurelleRepository uniteStructurelleRepository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    private UniteStructurelleEntity saveUniteStructurelle(String code) {
        UniteStructurelleEntity unite = new UniteStructurelleEntity();
        unite.setCode(code);
        unite.setAbreviation("ABR");
        unite.setLibelle("Libelle " + code);
        unite.setType(TypeUniteStructurelle.DIVISION);
        return uniteStructurelleRepository.save(unite);
    }

    @Test
    public void shouldSaveAndRetrieveResponsableUnite() {
        // Arrange
        Agent agent = saveAgent("R-11112222");
        UniteStructurelleEntity unite = saveUniteStructurelle("UR-01");

        ResponsableUniteEntity resp = new ResponsableUniteEntity();
        resp.setAgent(agent);
        resp.setUnite(unite);
        resp.setDateDebut(LocalDate.of(2023, 1, 1));
        resp.setDateFin(LocalDate.of(2024, 1, 1));

        // Act
        ResponsableUniteEntity savedResp = responsableUniteRepository.save(resp);
        Optional<ResponsableUniteEntity> retrievedResp = responsableUniteRepository.findById(savedResp.getId());

        // Assert
        assertTrue(retrievedResp.isPresent());
        assertEquals(agent.getId(), retrievedResp.get().getAgent().getId());
        assertEquals(unite.getId(), retrievedResp.get().getUnite().getId());
        assertNotNull(savedResp.getId());
    }

    @Test
    public void shouldDeleteResponsableUnite() {
        // Arrange
        Agent agent = saveAgent("R-DEL-123");
        UniteStructurelleEntity unite = saveUniteStructurelle("U-DEL-01");

        ResponsableUniteEntity resp = new ResponsableUniteEntity();
        resp.setAgent(agent);
        resp.setUnite(unite);

        ResponsableUniteEntity savedResp = responsableUniteRepository.save(resp);
        Long id = savedResp.getId();

        // Act
        responsableUniteRepository.deleteById(id);
        Optional<ResponsableUniteEntity> deletedResp = responsableUniteRepository.findById(id);

        // Assert
        assertFalse(deletedResp.isPresent());
    }

    @Test
    public void shouldCreateResponsableUnite() {
        // Arrange
        Agent agent = saveAgent("R-CRE-123");
        UniteStructurelleEntity unite = saveUniteStructurelle("U-CRE-01");

        ResponsableUniteEntity resp = new ResponsableUniteEntity();
        resp.setAgent(agent);
        resp.setUnite(unite);

        // Act
        ResponsableUniteEntity savedResp = responsableUniteRepository.save(resp);

        // Assert
        assertNotNull(savedResp);
        assertNotNull(savedResp.getId());
    }

    @Test
    public void shouldUpdateResponsableUnite() {
        // Arrange
        Agent agent1 = saveAgent("R-UPD-1");
        Agent agent2 = saveAgent("R-UPD-2");
        UniteStructurelleEntity unite = saveUniteStructurelle("U-UPD-01");

        ResponsableUniteEntity resp = new ResponsableUniteEntity();
        resp.setAgent(agent1);
        resp.setUnite(unite);
        
        ResponsableUniteEntity savedResp = responsableUniteRepository.save(resp);

        // Act
        savedResp.setAgent(agent2);
        ResponsableUniteEntity updatedResp = responsableUniteRepository.save(savedResp);
        Optional<ResponsableUniteEntity> retrievedResp = responsableUniteRepository.findById(updatedResp.getId());

        // Assert
        assertTrue(retrievedResp.isPresent());
        assertEquals(agent2.getId(), retrievedResp.get().getAgent().getId());
    }

    @Test
    public void shouldFindByAgentId() {
        // Arrange
        Agent agent = saveAgent("R-FND-123");
        UniteStructurelleEntity unite = saveUniteStructurelle("U-FND-01");

        ResponsableUniteEntity resp = new ResponsableUniteEntity();
        resp.setAgent(agent);
        resp.setUnite(unite);
        responsableUniteRepository.save(resp);

        // Act
        List<ResponsableUniteEntity> results = responsableUniteRepository.findByAgentId(agent.getId());

        // Assert
        assertFalse(results.isEmpty());
        assertEquals(1, results.size());
        assertEquals(agent.getId(), results.get(0).getAgent().getId());
    }
}
