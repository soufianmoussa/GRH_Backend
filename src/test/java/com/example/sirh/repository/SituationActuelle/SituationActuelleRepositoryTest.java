package com.example.sirh.repository.SituationActuelle;

import com.example.sirh.entity.SituationActuelle.SituationActuelleEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class SituationActuelleRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private SituationActuelleRepository repository;

    @Test
    public void shouldSaveAndRetrieveSituationActuelle() {
        SituationActuelleEntity entity = new SituationActuelleEntity();
        entity.setMatricule("M123");
        entity.setStructure("HQ");

        SituationActuelleEntity saved = repository.save(entity);
        Optional<SituationActuelleEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("M123", retrieved.get().getMatricule());
        assertEquals("HQ", retrieved.get().getStructure());
    }

    @Test
    public void shouldDeleteSituationActuelle() {
        SituationActuelleEntity entity = new SituationActuelleEntity();
        entity.setMatricule("M456");
        entity.setStructure("HQ");

        SituationActuelleEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<SituationActuelleEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldFindByMatricule() {
        SituationActuelleEntity entity = new SituationActuelleEntity();
        entity.setMatricule("M123");
        entity.setStructure("HQ");
        repository.save(entity);

        Page<SituationActuelleEntity> page = repository.findByMatricule("M123", Pageable.unpaged());

        assertFalse(page.isEmpty());
        assertEquals("M123", page.getContent().get(0).getMatricule());
    }

    @Test
    public void shouldFindByMatriculeIn() {
        SituationActuelleEntity entity = new SituationActuelleEntity();
        entity.setMatricule("M123");
        entity.setStructure("HQ");
        repository.save(entity);

        Page<SituationActuelleEntity> page = repository.findByMatriculeIn(List.of("M123"), Pageable.unpaged());

        assertFalse(page.isEmpty());
        assertEquals("M123", page.getContent().get(0).getMatricule());
    }
}
