package com.example.sirh.repository.distinctionsHonorifiques;

import com.example.sirh.entity.distinctionsHonorifiques.DistinctionHonorifique;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class DistinctionHonorifiqueRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private DistinctionHonorifiqueRepository repository;

    @Test
    public void shouldSaveAndRetrieveDistinction() {
        DistinctionHonorifique entity = new DistinctionHonorifique();
        entity.setMatricule("MAT123");
        entity.setDistinction("Test Distinction");

        DistinctionHonorifique saved = repository.save(entity);
        Optional<DistinctionHonorifique> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MAT123", retrieved.get().getMatricule());
        assertEquals("Test Distinction", retrieved.get().getDistinction());
    }

    @Test
    public void shouldDeleteDistinction() {
        DistinctionHonorifique entity = new DistinctionHonorifique();
        entity.setMatricule("MATDEL");
        entity.setDistinction("ToDelete");

        DistinctionHonorifique saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<DistinctionHonorifique> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateDistinction() {
        DistinctionHonorifique entity = new DistinctionHonorifique();
        entity.setMatricule("MATUPD");
        entity.setDistinction("OldDistinction");

        DistinctionHonorifique saved = repository.save(entity);

        saved.setDistinction("NewDistinction");
        DistinctionHonorifique updated = repository.save(saved);
        Optional<DistinctionHonorifique> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewDistinction", retrieved.get().getDistinction());
    }
}
