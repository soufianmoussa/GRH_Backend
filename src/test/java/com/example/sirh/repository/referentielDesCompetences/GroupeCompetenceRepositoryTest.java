package com.example.sirh.repository.referentielDesCompetences;

import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class GroupeCompetenceRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private GroupeCompetenceRepository repository;

    @Test
    public void shouldSaveAndRetrieveGroupe() {
        GroupeCompetenceEntity groupe = new GroupeCompetenceEntity();
        groupe.setName("IT");

        GroupeCompetenceEntity savedGroupe = repository.save(groupe);
        Optional<GroupeCompetenceEntity> retrievedGroupe = repository.findById(savedGroupe.getId());

        assertTrue(retrievedGroupe.isPresent());
        assertEquals("IT", retrievedGroupe.get().getName());
        assertNotNull(savedGroupe.getId());
    }

    @Test
    public void shouldDeleteGroupe() {
        GroupeCompetenceEntity groupe = new GroupeCompetenceEntity();
        groupe.setName("DeleteMe");
        GroupeCompetenceEntity savedGroupe = repository.save(groupe);
        Long id = savedGroupe.getId();

        repository.deleteById(id);
        Optional<GroupeCompetenceEntity> deletedGroupe = repository.findById(id);

        assertFalse(deletedGroupe.isPresent());
    }

    @Test
    public void shouldCheckIfExistsByName() {
        GroupeCompetenceEntity groupe = new GroupeCompetenceEntity();
        groupe.setName("UniqueName");
        repository.save(groupe);

        boolean exists = repository.existsByNameIgnoreCase("uniquename");
        assertTrue(exists);

        boolean notExists = repository.existsByNameIgnoreCase("othername");
        assertFalse(notExists);
    }
}
