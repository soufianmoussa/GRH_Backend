package com.example.sirh.modules.diplomas.repository;

import com.example.sirh.modules.diplomas.entity.SpecialiteEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class SpecialiteRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private SpecialiteRepository repository;

    @Test
    public void shouldSaveAndRetrieveSpecialite() {
        SpecialiteEntity entity = new SpecialiteEntity();
        entity.setLibelle("TestSpecialite");

        SpecialiteEntity saved = repository.save(entity);
        Optional<SpecialiteEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestSpecialite", retrieved.get().getLibelle());
    }

    @Test
    public void shouldDeleteSpecialite() {
        SpecialiteEntity entity = new SpecialiteEntity();
        entity.setLibelle("DeleteMe");
        SpecialiteEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<SpecialiteEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }
}
