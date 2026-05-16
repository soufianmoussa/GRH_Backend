package com.example.sirh.repository.historiqueAffectation;

import com.example.sirh.entity.historiqueAffectation.HistoriqueAffectationEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class HistoriqueAffectationRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private HistoriqueAffectationRepository repository;

    @Test
    public void shouldSaveAndRetrieveHistoriqueAffectation() {
        HistoriqueAffectationEntity entity = new HistoriqueAffectationEntity();
        entity.setMatricule("MAT123");
        entity.setDateEffet(LocalDate.of(2024, 1, 1));

        HistoriqueAffectationEntity saved = repository.save(entity);
        Optional<HistoriqueAffectationEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MAT123", retrieved.get().getMatricule());
    }

    @Test
    public void shouldDeleteHistoriqueAffectation() {
        HistoriqueAffectationEntity entity = new HistoriqueAffectationEntity();
        entity.setMatricule("MAT_DEL");
        entity.setDateEffet(LocalDate.of(2024, 1, 1));

        HistoriqueAffectationEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<HistoriqueAffectationEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateHistoriqueAffectation() {
        HistoriqueAffectationEntity entity = new HistoriqueAffectationEntity();
        entity.setMatricule("MAT_UPD");
        entity.setDateEffet(LocalDate.of(2024, 1, 1));

        HistoriqueAffectationEntity saved = repository.save(entity);

        saved.setMatricule("MAT_UPD_NEW");
        HistoriqueAffectationEntity updated = repository.save(saved);
        Optional<HistoriqueAffectationEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MAT_UPD_NEW", retrieved.get().getMatricule());
    }
}
