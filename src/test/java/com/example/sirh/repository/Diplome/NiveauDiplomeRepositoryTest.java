package com.example.sirh.modules.diplomas.repository;

import com.example.sirh.modules.diplomas.entity.NiveauDiplomeEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class NiveauDiplomeRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private NiveauDiplomeRepository repository;

    @Test
    public void shouldSaveAndRetrieveNiveauDiplome() {
        NiveauDiplomeEntity entity = new NiveauDiplomeEntity();
        entity.setLibelle("TestNiveau");

        NiveauDiplomeEntity saved = repository.save(entity);
        Optional<NiveauDiplomeEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestNiveau", retrieved.get().getLibelle());
    }

    @Test
    public void shouldDeleteNiveauDiplome() {
        NiveauDiplomeEntity entity = new NiveauDiplomeEntity();
        entity.setLibelle("DeleteMe");
        NiveauDiplomeEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<NiveauDiplomeEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }
}
