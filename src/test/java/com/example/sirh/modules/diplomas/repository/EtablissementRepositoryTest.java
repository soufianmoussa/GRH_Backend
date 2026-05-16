package com.example.sirh.modules.diplomas.repository;

import com.example.sirh.modules.diplomas.entity.EtablissementEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class EtablissementRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private EtablissementRepository repository;

    @Test
    public void shouldSaveAndRetrieveEtablissement() {
        EtablissementEntity entity = new EtablissementEntity();
        entity.setLibelle("TestEtab");

        EtablissementEntity saved = repository.save(entity);
        Optional<EtablissementEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestEtab", retrieved.get().getLibelle());
    }

    @Test
    public void shouldDeleteEtablissement() {
        EtablissementEntity entity = new EtablissementEntity();
        entity.setLibelle("DeleteMe");
        EtablissementEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<EtablissementEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }
}
