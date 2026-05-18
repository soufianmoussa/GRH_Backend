package com.example.sirh.modules.finance.repository;

import com.example.sirh.modules.finance.entity.CaisseRetraite;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CaisseRetraiteRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private CaisseRetraiteRepository repository;

    @Test
    public void shouldSaveAndRetrieveCaisse() {
        CaisseRetraite entity = new CaisseRetraite();
        entity.setMatricule("MAT123");
        entity.setCaisseCotisation("Caisse Test");

        CaisseRetraite saved = repository.save(entity);
        Optional<CaisseRetraite> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MAT123", retrieved.get().getMatricule());
        assertEquals("Caisse Test", retrieved.get().getCaisseCotisation());
    }

    @Test
    public void shouldDeleteCaisse() {
        CaisseRetraite entity = new CaisseRetraite();
        entity.setMatricule("MATDEL");
        entity.setCaisseCotisation("ToDelete");

        CaisseRetraite saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<CaisseRetraite> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateCaisse() {
        CaisseRetraite entity = new CaisseRetraite();
        entity.setMatricule("MATUPD");
        entity.setCaisseCotisation("OldCaisse");

        CaisseRetraite saved = repository.save(entity);

        saved.setCaisseCotisation("NewCaisse");
        CaisseRetraite updated = repository.save(saved);
        Optional<CaisseRetraite> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewCaisse", retrieved.get().getCaisseCotisation());
    }
}
