package com.example.sirh.repository.gestionOrganisationelle;

import com.example.sirh.entity.gestionOrganisationelle.FonctionEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class FonctionRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private FonctionRepository repository;

    @Test
    public void shouldSaveAndRetrieveFonction() {
        FonctionEntity entity = new FonctionEntity();
        entity.setCode("F01");
        entity.setLibelle("Fonction Test");

        FonctionEntity saved = repository.save(entity);
        Optional<FonctionEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("F01", retrieved.get().getCode());
        assertEquals("Fonction Test", retrieved.get().getLibelle());
    }

    @Test
    public void shouldDeleteFonction() {
        FonctionEntity entity = new FonctionEntity();
        entity.setCode("F02");
        entity.setLibelle("ToDelete");

        FonctionEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<FonctionEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateFonction() {
        FonctionEntity entity = new FonctionEntity();
        entity.setCode("F03");
        entity.setLibelle("OldLibelle");

        FonctionEntity saved = repository.save(entity);

        saved.setLibelle("NewLibelle");
        FonctionEntity updated = repository.save(saved);
        Optional<FonctionEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewLibelle", retrieved.get().getLibelle());
    }
}
