package com.example.sirh.repository.DemandeAttestation;

import com.example.sirh.entity.DemandeAttestation.DemandeAttestationEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class DemandeAttestationRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private DemandeAttestationRepository repository;

    @Test
    public void shouldSaveAndRetrieveDemandeAttestation() {
        DemandeAttestationEntity entity = new DemandeAttestationEntity();
        entity.setMatricule("12345");
        entity.setType("Travail");
        entity.setDateCreation(LocalDate.of(2023, 1, 1));

        DemandeAttestationEntity saved = repository.save(entity);
        Optional<DemandeAttestationEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("12345", retrieved.get().getMatricule());
        assertEquals("Travail", retrieved.get().getType());
    }

    @Test
    public void shouldDeleteDemandeAttestation() {
        DemandeAttestationEntity entity = new DemandeAttestationEntity();
        entity.setMatricule("DEL123");
        entity.setType("ToDelete");

        DemandeAttestationEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<DemandeAttestationEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateDemandeAttestation() {
        DemandeAttestationEntity entity = new DemandeAttestationEntity();
        entity.setMatricule("UPD123");
        entity.setType("OldType");

        DemandeAttestationEntity saved = repository.save(entity);

        saved.setType("NewType");
        DemandeAttestationEntity updated = repository.save(saved);
        Optional<DemandeAttestationEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("NewType", retrieved.get().getType());
    }
}
