package com.example.sirh.repository.notesAnnuelles;

import com.example.sirh.entity.notesAnnuelles.NoteAnnuelleEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class NoteAnnuelleRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private NoteAnnuelleRepository repository;

    @Test
    public void shouldSaveAndRetrieveNoteAnnuelle() {
        NoteAnnuelleEntity entity = new NoteAnnuelleEntity();
        entity.setMatricule("MAT123");
        entity.setNoteCP(15);

        NoteAnnuelleEntity saved = repository.save(entity);
        Optional<NoteAnnuelleEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MAT123", retrieved.get().getMatricule());
    }

    @Test
    public void shouldDeleteNoteAnnuelle() {
        NoteAnnuelleEntity entity = new NoteAnnuelleEntity();
        entity.setMatricule("MAT_DEL");
        entity.setNoteCP(15);

        NoteAnnuelleEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<NoteAnnuelleEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateNoteAnnuelle() {
        NoteAnnuelleEntity entity = new NoteAnnuelleEntity();
        entity.setMatricule("MAT_UPD");
        entity.setNoteCP(15);

        NoteAnnuelleEntity saved = repository.save(entity);

        saved.setNoteCP(18);
        NoteAnnuelleEntity updated = repository.save(saved);
        Optional<NoteAnnuelleEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals(18, retrieved.get().getNoteCP());
    }
}
