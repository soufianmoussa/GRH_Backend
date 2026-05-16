package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.organization.entity.Activite;
import com.example.sirh.modules.organization.entity.PosteTravail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ActiviteRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private ActiviteRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private PosteTravailRepository posteTravailRepository;

    private PosteTravail posteTravail;

    @BeforeEach
    public void setUp() {
        PosteTravail pt = new PosteTravail();
        pt.setDesignationObjet("Développeur");
        posteTravail = posteTravailRepository.save(pt);
    }

    @Test
    public void shouldSaveAndRetrieveActivite() {
        Activite entity = new Activite();
        entity.setDesignationObjet("Coder");
        entity.setPosteTravail(posteTravail);

        Activite saved = repository.save(entity);
        Optional<Activite> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Coder", retrieved.get().getDesignationObjet());
    }

    @Test
    public void shouldDeleteActivite() {
        Activite entity = new Activite();
        entity.setDesignationObjet("Tester");
        entity.setPosteTravail(posteTravail);

        Activite saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<Activite> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateActivite() {
        Activite entity = new Activite();
        entity.setDesignationObjet("Deployer");
        entity.setPosteTravail(posteTravail);

        Activite saved = repository.save(entity);

        saved.setDesignationObjet("Deployer Pro");
        Activite updated = repository.save(saved);
        Optional<Activite> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Deployer Pro", retrieved.get().getDesignationObjet());
    }
}
