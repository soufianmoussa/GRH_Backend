package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.organization.entity.PosteTravail;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class PosteTravailRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private PosteTravailRepository repository;

    @Test
    public void shouldSaveAndRetrievePosteTravail() {
        PosteTravail entity = new PosteTravail();
        entity.setDesignationObjet("Admin BD");

        PosteTravail saved = repository.save(entity);
        Optional<PosteTravail> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Admin BD", retrieved.get().getDesignationObjet());
    }

    @Test
    public void shouldDeletePosteTravail() {
        PosteTravail entity = new PosteTravail();
        entity.setDesignationObjet("Admin Sys");

        PosteTravail saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<PosteTravail> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdatePosteTravail() {
        PosteTravail entity = new PosteTravail();
        entity.setDesignationObjet("Support");

        PosteTravail saved = repository.save(entity);

        saved.setDesignationObjet("Support N1");
        PosteTravail updated = repository.save(saved);
        Optional<PosteTravail> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Support N1", retrieved.get().getDesignationObjet());
    }
}
