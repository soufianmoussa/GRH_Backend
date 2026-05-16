package com.example.sirh.repository.Diplome;

import com.example.sirh.entity.Diplome.FormationInitialeEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class FormationInitialeRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private FormationInitialeRepository repository;

    @Test
    public void shouldSaveAndRetrieveFormationInitiale() {
        FormationInitialeEntity entity = new FormationInitialeEntity();
        entity.setLibelle("TestFormation");

        FormationInitialeEntity saved = repository.save(entity);
        Optional<FormationInitialeEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("TestFormation", retrieved.get().getLibelle());
    }

    @Test
    public void shouldDeleteFormationInitiale() {
        FormationInitialeEntity entity = new FormationInitialeEntity();
        entity.setLibelle("DeleteMe");
        FormationInitialeEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<FormationInitialeEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }
}
