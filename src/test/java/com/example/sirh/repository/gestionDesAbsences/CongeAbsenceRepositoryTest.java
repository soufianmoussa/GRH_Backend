package com.example.sirh.repository.gestionDesAbsences;

import com.example.sirh.entity.gestionDesAbsences.CongeAbsence;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CongeAbsenceRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private CongeAbsenceRepository repository;

    @Test
    public void shouldSaveAndRetrieveCongeAbsence() {
        CongeAbsence entity = new CongeAbsence();
        entity.setDateDebut(LocalDate.of(2024, 1, 1));
        entity.setDateFin(LocalDate.of(2024, 1, 5));
        entity.setDuree(5);

        CongeAbsence saved = repository.save(entity);
        Optional<CongeAbsence> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(5, retrieved.get().getDuree());
    }

    @Test
    public void shouldDeleteCongeAbsence() {
        CongeAbsence entity = new CongeAbsence();
        entity.setDateDebut(LocalDate.of(2024, 1, 1));
        entity.setDateFin(LocalDate.of(2024, 1, 5));
        entity.setDuree(5);

        CongeAbsence saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<CongeAbsence> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateCongeAbsence() {
        CongeAbsence entity = new CongeAbsence();
        entity.setDateDebut(LocalDate.of(2024, 1, 1));
        entity.setDateFin(LocalDate.of(2024, 1, 5));
        entity.setDuree(5);

        CongeAbsence saved = repository.save(entity);

        saved.setDuree(10);
        CongeAbsence updated = repository.save(saved);
        Optional<CongeAbsence> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(10, retrieved.get().getDuree());
    }
}
