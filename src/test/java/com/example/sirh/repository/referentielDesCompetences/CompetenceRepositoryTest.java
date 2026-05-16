package com.example.sirh.repository.referentielDesCompetences;

import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CompetenceRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private CompetenceRepository competenceRepository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private GroupeCompetenceRepository groupeCompetenceRepository;

    private GroupeCompetenceEntity saveGroupe(String name) {
        GroupeCompetenceEntity groupe = new GroupeCompetenceEntity();
        groupe.setName(name);
        return groupeCompetenceRepository.save(groupe);
    }

    @Test
    public void shouldSaveAndRetrieveCompetence() {
        GroupeCompetenceEntity groupe = saveGroupe("IT");
        CompetenceEntity competence = CompetenceEntity.builder()
                .competence("Java")
                .description("Dev Java")
                .groupe(groupe)
                .build();

        CompetenceEntity savedCompetence = competenceRepository.save(competence);
        Optional<CompetenceEntity> retrievedCompetence = competenceRepository.findById(savedCompetence.getId());

        assertTrue(retrievedCompetence.isPresent());
        assertEquals("Java", retrievedCompetence.get().getCompetence());
        assertNotNull(savedCompetence.getId());
    }

    @Test
    public void shouldDeleteCompetence() {
        GroupeCompetenceEntity groupe = saveGroupe("IT");
        CompetenceEntity competence = CompetenceEntity.builder()
                .competence("DeleteMe")
                .description("To be deleted")
                .groupe(groupe)
                .build();

        CompetenceEntity savedCompetence = competenceRepository.save(competence);
        Long id = savedCompetence.getId();

        competenceRepository.deleteById(id);
        Optional<CompetenceEntity> deletedCompetence = competenceRepository.findById(id);

        assertFalse(deletedCompetence.isPresent());
    }

    @Test
    public void shouldUpdateCompetence() {
        GroupeCompetenceEntity groupe = saveGroupe("IT");
        CompetenceEntity competence = CompetenceEntity.builder()
                .competence("OldName")
                .description("Old Desc")
                .groupe(groupe)
                .build();
        CompetenceEntity savedCompetence = competenceRepository.save(competence);

        savedCompetence.setCompetence("NewName");
        CompetenceEntity updatedCompetence = competenceRepository.save(savedCompetence);
        Optional<CompetenceEntity> retrievedCompetence = competenceRepository.findById(updatedCompetence.getId());

        assertTrue(retrievedCompetence.isPresent());
        assertEquals("NewName", retrievedCompetence.get().getCompetence());
    }
}
