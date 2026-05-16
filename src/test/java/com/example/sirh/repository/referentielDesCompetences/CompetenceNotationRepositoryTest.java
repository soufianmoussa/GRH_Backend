package com.example.sirh.repository.referentielDesCompetences;

import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import com.example.sirh.entity.referentielDesCompetences.CompetenceNotationEntity;
import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import com.example.sirh.repository.agent.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import com.example.sirh.enums.NotationEnum;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CompetenceNotationRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private CompetenceNotationRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private CompetenceRepository competenceRepository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private GroupeCompetenceRepository groupeCompetenceRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    private CompetenceEntity saveCompetence(String name) {
        GroupeCompetenceEntity groupe = new GroupeCompetenceEntity();
        groupe.setName("IT");
        groupe = groupeCompetenceRepository.save(groupe);

        CompetenceEntity competence = CompetenceEntity.builder()
                .competence(name)
                .description("Desc")
                .groupe(groupe)
                .build();
        return competenceRepository.save(competence);
    }

    @Test
    public void shouldSaveAndRetrieveNotation() {
        Agent agent = saveAgent("12345");
        CompetenceEntity competence = saveCompetence("Java");

        CompetenceNotationEntity notation = CompetenceNotationEntity.builder()
                .agent(agent)
                .competence(competence)
                .notation(NotationEnum.TRES_UTILE)
                .build();

        CompetenceNotationEntity savedNotation = repository.save(notation);
        Optional<CompetenceNotationEntity> retrievedNotation = repository.findById(savedNotation.getId());

        assertTrue(retrievedNotation.isPresent());
        assertEquals(NotationEnum.TRES_UTILE, retrievedNotation.get().getNotation());
        assertEquals("12345", retrievedNotation.get().getAgent().getMatricule());
    }

    @Test
    public void shouldFindAllByAgentId() {
        Agent agent = saveAgent("67890");
        CompetenceEntity competence = saveCompetence("Spring");

        CompetenceNotationEntity notation = CompetenceNotationEntity.builder()
                .agent(agent)
                .competence(competence)
                .notation(NotationEnum.UTILE)
                .build();
        repository.save(notation);

        List<CompetenceNotationEntity> notations = repository.findAllByAgentId(agent.getId());

        assertFalse(notations.isEmpty());
        assertEquals(1, notations.size());
        assertEquals(NotationEnum.UTILE, notations.get(0).getNotation());
    }

    @Test
    public void shouldFindByAgentIdAndCompetenceId() {
        Agent agent = saveAgent("11223");
        CompetenceEntity competence = saveCompetence("Angular");

        CompetenceNotationEntity notation = CompetenceNotationEntity.builder()
                .agent(agent)
                .competence(competence)
                .notation(NotationEnum.ELEMENTAIRE)
                .build();
        repository.save(notation);

        Optional<CompetenceNotationEntity> found = repository.findByAgentIdAndCompetenceId(agent.getId(), competence.getId());

        assertTrue(found.isPresent());
        assertEquals(NotationEnum.ELEMENTAIRE, found.get().getNotation());
    }

    @Test
    public void shouldDeleteAllByAgentId() {
        Agent agent = saveAgent("44556");
        CompetenceEntity competence = saveCompetence("React");

        CompetenceNotationEntity notation = CompetenceNotationEntity.builder()
                .agent(agent)
                .competence(competence)
                .notation(NotationEnum.INUTILISABLE)
                .build();
        repository.save(notation);

        repository.deleteAllByAgentId(agent.getId());

        List<CompetenceNotationEntity> notations = repository.findAllByAgentId(agent.getId());
        assertTrue(notations.isEmpty());
    }
}
