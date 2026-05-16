package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.EchelonEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class EchelonRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private EchelonRepository repository;

    @Test
    public void shouldSaveAndRetrieveEchelon() {
        EchelonEntity entity = new EchelonEntity();
        entity.setEchelon("TestEchon");

        EchelonEntity saved = repository.save(entity);
        Optional<EchelonEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestEchon", retrieved.get().getEchelon());
    }

    @Test
    public void shouldDeleteEchelon() {
        EchelonEntity entity = new EchelonEntity();
        entity.setEchelon("DelEchon");
        
        EchelonEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<EchelonEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateEchelon() {
        EchelonEntity entity = new EchelonEntity();
        entity.setEchelon("OldEchon");

        EchelonEntity saved = repository.save(entity);

        saved.setEchelon("NewEchon");
        EchelonEntity updated = repository.save(saved);
        Optional<EchelonEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewEchon", retrieved.get().getEchelon());
    }
}
