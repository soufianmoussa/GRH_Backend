package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class UniteStructurelleRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private UniteStructurelleRepository uniteStructurelleRepository;

    @Test
    public void shouldSaveAndRetrieveUniteStructurelle() {
        // Arrange
        UniteStructurelleEntity unite = new UniteStructurelleEntity();
        unite.setCode("DIR-01");
        unite.setAbreviation("DIR");
        unite.setLibelle("Direction Globale");
        unite.setType(TypeUniteStructurelle.DIRECTION);

        // Act
        UniteStructurelleEntity savedUnite = uniteStructurelleRepository.save(unite);
        Optional<UniteStructurelleEntity> retrievedUnite = uniteStructurelleRepository.findById(savedUnite.getId());

        // Assert
        assertTrue(retrievedUnite.isPresent());
        assertEquals("DIR-01", retrievedUnite.get().getCode());
        assertEquals(TypeUniteStructurelle.DIRECTION, retrievedUnite.get().getType());
        assertNotNull(savedUnite.getId());
    }

    @Test
    public void shouldDeleteUniteStructurelle() {
        // Arrange
        UniteStructurelleEntity unite = new UniteStructurelleEntity();
        unite.setCode("DEL-01");
        unite.setAbreviation("DEL");
        unite.setLibelle("To Delete");
        unite.setType(TypeUniteStructurelle.SERVICE);

        UniteStructurelleEntity savedUnite = uniteStructurelleRepository.save(unite);
        Long id = savedUnite.getId();

        // Act
        uniteStructurelleRepository.deleteById(id);
        Optional<UniteStructurelleEntity> deletedUnite = uniteStructurelleRepository.findById(id);

        // Assert
        assertFalse(deletedUnite.isPresent());
    }

    @Test
    public void shouldCreateUniteStructurelle() {
        // Arrange
        UniteStructurelleEntity unite = new UniteStructurelleEntity();
        unite.setCode("NEW-01");
        unite.setAbreviation("NEW");
        unite.setLibelle("New Service");
        unite.setType(TypeUniteStructurelle.DIVISION);

        // Act
        UniteStructurelleEntity savedUnite = uniteStructurelleRepository.save(unite);

        // Assert
        assertNotNull(savedUnite);
        assertNotNull(savedUnite.getId());
        assertEquals("NEW-01", savedUnite.getCode());
    }

    @Test
    public void shouldUpdateUniteStructurelle() {
        // Arrange
        UniteStructurelleEntity unite = new UniteStructurelleEntity();
        unite.setCode("UPD-01");
        unite.setAbreviation("UPD");
        unite.setLibelle("Update Me");
        unite.setType(TypeUniteStructurelle.DIRECTION);
        
        UniteStructurelleEntity savedUnite = uniteStructurelleRepository.save(unite);

        // Act
        savedUnite.setLibelle("Updated Service");
        savedUnite.setType(TypeUniteStructurelle.DIVISION);
        UniteStructurelleEntity updatedUnite = uniteStructurelleRepository.save(savedUnite);
        Optional<UniteStructurelleEntity> retrievedUnite = uniteStructurelleRepository.findById(updatedUnite.getId());

        // Assert
        assertTrue(retrievedUnite.isPresent());
        assertEquals("Updated Service", retrievedUnite.get().getLibelle());
        assertEquals(TypeUniteStructurelle.DIVISION, retrievedUnite.get().getType());
    }

    @Test
    public void shouldCheckIfCodeExists() {
        // Arrange
        UniteStructurelleEntity unite = new UniteStructurelleEntity();
        unite.setCode("CHK-01");
        unite.setAbreviation("CHK");
        unite.setLibelle("Check Method");
        unite.setType(TypeUniteStructurelle.SERVICE);
        uniteStructurelleRepository.save(unite);

        // Act
        boolean exists = uniteStructurelleRepository.existsByCode("CHK-01");
        boolean existsNot = uniteStructurelleRepository.existsByCode("FALSE-CODE");

        // Assert
        assertTrue(exists);
        assertFalse(existsNot);
    }
}
