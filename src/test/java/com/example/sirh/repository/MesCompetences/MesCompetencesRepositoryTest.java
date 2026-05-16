package com.example.sirh.repository.MesCompetences;

import com.example.sirh.entity.MesCompetences.MesCompetencesEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class MesCompetencesRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private MesCompetencesRepository repository;

    @Test
    public void shouldSaveAndRetrieveMesCompetences() {
        MesCompetencesEntity entity = new MesCompetencesEntity();
        entity.setMatricule("MAT123");
        entity.setCompetence("Java");

        MesCompetencesEntity saved = repository.save(entity);
        Optional<MesCompetencesEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MAT123", retrieved.get().getMatricule());
    }

    @Test
    public void shouldDeleteMesCompetences() {
        MesCompetencesEntity entity = new MesCompetencesEntity();
        entity.setMatricule("MAT_DEL");
        entity.setCompetence("Java");

        MesCompetencesEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<MesCompetencesEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateMesCompetences() {
        MesCompetencesEntity entity = new MesCompetencesEntity();
        entity.setMatricule("MAT_UPD");
        entity.setCompetence("Java");

        MesCompetencesEntity saved = repository.save(entity);

        saved.setMatricule("MAT_UPD_NEW");
        MesCompetencesEntity updated = repository.save(saved);
        Optional<MesCompetencesEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MAT_UPD_NEW", retrieved.get().getMatricule());
    }
}
