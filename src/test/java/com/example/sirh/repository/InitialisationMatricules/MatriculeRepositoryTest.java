package com.example.sirh.repository.InitialisationMatricules;

import com.example.sirh.entity.InitialisationMatricules.MatriculeEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class MatriculeRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private MatriculeRepository repository;

    @Test
    public void shouldSaveAndRetrieveMatricule() {
        MatriculeEntity entity = new MatriculeEntity();
        entity.setMatricule("MAT123");
        entity.setDomaine("IT");

        MatriculeEntity saved = repository.save(entity);
        Optional<MatriculeEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MAT123", retrieved.get().getMatricule());
        assertEquals("IT", retrieved.get().getDomaine());
    }

    @Test
    public void shouldDeleteMatricule() {
        MatriculeEntity entity = new MatriculeEntity();
        entity.setMatricule("MATDEL");
        entity.setDomaine("ToDelete");

        MatriculeEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<MatriculeEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateMatricule() {
        MatriculeEntity entity = new MatriculeEntity();
        entity.setMatricule("MATUPD");
        entity.setDomaine("OldDom");

        MatriculeEntity saved = repository.save(entity);

        saved.setDomaine("NewDom");
        MatriculeEntity updated = repository.save(saved);
        Optional<MatriculeEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewDom", retrieved.get().getDomaine());
    }
}
