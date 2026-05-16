package com.example.sirh.modules.diplomas.repository;

import com.example.sirh.modules.diplomas.entity.TypeEtablissementEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class TypeEtablissementRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private TypeEtablissementRepository repository;

    @Test
    public void shouldSaveAndRetrieveTypeEtablissement() {
        TypeEtablissementEntity entity = new TypeEtablissementEntity();
        entity.setLibelle("TestType");

        TypeEtablissementEntity saved = repository.save(entity);
        Optional<TypeEtablissementEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestType", retrieved.get().getLibelle());
    }

    @Test
    public void shouldDeleteTypeEtablissement() {
        TypeEtablissementEntity entity = new TypeEtablissementEntity();
        entity.setLibelle("DeleteMe");
        TypeEtablissementEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<TypeEtablissementEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }
}
