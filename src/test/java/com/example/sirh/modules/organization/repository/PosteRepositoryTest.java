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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class PosteRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private PosteRepository posteRepository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AffectationAgentPosteRepository affectationAgentPosteRepository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    @Test
    public void shouldSaveAndRetrievePoste() {
        PosteEntity poste = new PosteEntity();
        poste.setCodeCourt("P-CREA");
        poste.setLibelleDuPoste("Poste De Creation");

        PosteEntity saved = posteRepository.save(poste);

        assertNotNull(saved.getId());
        assertTrue(posteRepository.findById(saved.getId()).isPresent());
    }

    @Test
    public void shouldCheckExistsByCodeCourt() {
        PosteEntity poste = new PosteEntity();
        poste.setCodeCourt("P-EXTS");
        poste.setLibelleDuPoste("Poste Exists");
        posteRepository.save(poste);

        assertTrue(posteRepository.existsByCodeCourt("P-EXTS"));
        assertFalse(posteRepository.existsByCodeCourt("P-NONE"));
    }

    @Test
    public void shouldCheckExistsByCodeCourtAndIdNot() {
        PosteEntity poste1 = new PosteEntity();
        poste1.setCodeCourt("P-EXT-1");
        poste1.setLibelleDuPoste("Poste 1");
        PosteEntity saved1 = posteRepository.save(poste1);

        PosteEntity poste2 = new PosteEntity();
        poste2.setCodeCourt("P-EXT-2");
        poste2.setLibelleDuPoste("Poste 2");
        PosteEntity saved2 = posteRepository.save(poste2);

        assertTrue(posteRepository.existsByCodeCourtAndIdNot("P-EXT-1", saved2.getId()));
        assertFalse(posteRepository.existsByCodeCourtAndIdNot("P-EXT-1", saved1.getId()));
    }

    @Test
    public void shouldFindPostesWithoutActiveAffectation() {
        // Create Poste 1 (No affectation)
        PosteEntity poste1 = new PosteEntity();
        poste1.setCodeCourt("P-NOAFF");
        poste1.setLibelleDuPoste("Poste No Affectation");
        posteRepository.save(poste1);

        // Create Poste 2 (With active affectation)
        PosteEntity poste2 = new PosteEntity();
        poste2.setCodeCourt("P-ACTAF");
        poste2.setLibelleDuPoste("Poste Active Affectation");
        PosteEntity savedPoste2 = posteRepository.save(poste2);

        Agent agent = new Agent();
        agent.setMatricule("A-12345");
        Agent savedAgent = agentRepository.save(agent);

        AffectationAgentPosteEntity affectation = new AffectationAgentPosteEntity();
        affectation.setPoste(savedPoste2);
        affectation.setAgent(savedAgent);
        affectation.setStatut(StatutAffectation.ACTIVE);
        affectation.setDateDebut(LocalDate.now());
        affectationAgentPosteRepository.save(affectation);

        List<PosteEntity> result = posteRepository.findPostesWithoutActiveAffectation();

        // Ensure poste1 is in the list, but not poste2
        assertTrue(result.stream().anyMatch(p -> p.getCodeCourt().equals("P-NOAFF")));
        assertFalse(result.stream().anyMatch(p -> p.getCodeCourt().equals("P-ACTAF")));
    }
}
