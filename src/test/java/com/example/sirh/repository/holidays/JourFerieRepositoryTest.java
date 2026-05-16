package com.example.sirh.modules.leave.repository;

import com.example.sirh.modules.leave.entity.JourFerie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class JourFerieRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private JourFerieRepository repository;

    @Test
    public void shouldSaveAndRetrieveJourFerie() {
        JourFerie entity = new JourFerie();
        entity.setDate(LocalDate.of(2024, 1, 1));
        entity.setLabel("Nouvel An");
        entity.setCountryCode("MA");

        JourFerie saved = repository.save(entity);
        Optional<JourFerie> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Nouvel An", retrieved.get().getLabel());
    }

    @Test
    public void shouldDeleteJourFerie() {
        JourFerie entity = new JourFerie();
        entity.setDate(LocalDate.of(2024, 1, 1));
        entity.setLabel("Nouvel An");
        entity.setCountryCode("MA");

        JourFerie saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<JourFerie> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateJourFerie() {
        JourFerie entity = new JourFerie();
        entity.setDate(LocalDate.of(2024, 1, 1));
        entity.setLabel("Nouvel An");
        entity.setCountryCode("MA");

        JourFerie saved = repository.save(entity);

        saved.setLabel("New Year");
        JourFerie updated = repository.save(saved);
        Optional<JourFerie> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("New Year", retrieved.get().getLabel());
    }
}
