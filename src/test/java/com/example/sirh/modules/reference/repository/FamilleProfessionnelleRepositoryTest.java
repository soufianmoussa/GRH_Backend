package com.example.sirh.modules.reference.repository;

import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class FamilleProfessionnelleRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private FamilleProfessionnelleRepository repository;

    @Test
    public void shouldSaveAndRetrieveFamilleProfessionnelle() {
        FamilleProfessionnelleEntity entity = new FamilleProfessionnelleEntity();
        entity.setFamille("Informatique");

        FamilleProfessionnelleEntity saved = repository.save(entity);
        Optional<FamilleProfessionnelleEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Informatique", retrieved.get().getFamille());
    }

    @Test
    public void shouldDeleteFamilleProfessionnelle() {
        FamilleProfessionnelleEntity entity = new FamilleProfessionnelleEntity();
        entity.setFamille("RH-" + UUID.randomUUID());

        FamilleProfessionnelleEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<FamilleProfessionnelleEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateFamilleProfessionnelle() {
        FamilleProfessionnelleEntity entity = new FamilleProfessionnelleEntity();
        entity.setFamille("Finance");

        FamilleProfessionnelleEntity saved = repository.save(entity);

        saved.setFamille("Comptabilité");
        FamilleProfessionnelleEntity updated = repository.save(saved);
        Optional<FamilleProfessionnelleEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Comptabilité", retrieved.get().getFamille());
    }
}
