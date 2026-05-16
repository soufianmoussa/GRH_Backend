package com.example.sirh.modules.reference.repository;

import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class FamilleEmploiRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private FamilleEmploiRepository repository;

    @Test
    public void shouldSaveAndRetrieveFamilleEmploi() {
        FamilleEmploiEntity entity = new FamilleEmploiEntity();
        entity.setFamillesEmploi("Informatique");

        FamilleEmploiEntity saved = repository.save(entity);
        Optional<FamilleEmploiEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Informatique", retrieved.get().getFamillesEmploi());
    }

    @Test
    public void shouldDeleteFamilleEmploi() {
        FamilleEmploiEntity entity = new FamilleEmploiEntity();
        entity.setFamillesEmploi("RH-" + UUID.randomUUID());

        FamilleEmploiEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<FamilleEmploiEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateFamilleEmploi() {
        FamilleEmploiEntity entity = new FamilleEmploiEntity();
        entity.setFamillesEmploi("Finance");

        FamilleEmploiEntity saved = repository.save(entity);

        saved.setFamillesEmploi("Comptabilité");
        FamilleEmploiEntity updated = repository.save(saved);
        Optional<FamilleEmploiEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Comptabilité", retrieved.get().getFamillesEmploi());
    }
}
