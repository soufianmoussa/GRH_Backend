package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.EchelleEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class EchelleRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private EchelleRepository repository;

    @Test
    public void shouldSaveAndRetrieveEchelle() {
        EchelleEntity entity = new EchelleEntity();
        entity.setEchelle("TestEch");

        EchelleEntity saved = repository.save(entity);
        Optional<EchelleEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestEch", retrieved.get().getEchelle());
    }

    @Test
    public void shouldDeleteEchelle() {
        EchelleEntity entity = new EchelleEntity();
        entity.setEchelle("DelEch");
        
        EchelleEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<EchelleEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateEchelle() {
        EchelleEntity entity = new EchelleEntity();
        entity.setEchelle("OldEch");

        EchelleEntity saved = repository.save(entity);

        saved.setEchelle("NewEch");
        EchelleEntity updated = repository.save(saved);
        Optional<EchelleEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewEch", retrieved.get().getEchelle());
    }
}
