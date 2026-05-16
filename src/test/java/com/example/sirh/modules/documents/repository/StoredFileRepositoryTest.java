package com.example.sirh.modules.documents.repository;

import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class StoredFileRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private StoredFileRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    private StoredFile createValidStoredFile() {
        StoredFile file = new StoredFile();
        file.setObjectName("test_" + System.currentTimeMillis() + ".pdf");
        file.setOriginalFileName("test.pdf");
        file.setContentType("application/pdf");
        file.setSize(1024L);
        file.setBucketName("test-bucket");
        file.setUploadedAt(LocalDateTime.now());
        file.setFileCategory(FileCategory.MEDICAL_CERTIFICATE);
        return file;
    }

    @Test
    public void shouldSaveAndRetrieveStoredFile() {
        StoredFile file = createValidStoredFile();

        StoredFile saved = repository.save(file);
        Optional<StoredFile> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("test.pdf", retrieved.get().getOriginalFileName());
        assertEquals(FileCategory.MEDICAL_CERTIFICATE, retrieved.get().getFileCategory());
    }

    @Test
    public void shouldDeleteStoredFile() {
        StoredFile file = createValidStoredFile();

        StoredFile saved = repository.save(file);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<StoredFile> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldFindByAgentIdAndFileCategory() {
        Agent agent = saveAgent("M123");
        StoredFile file = createValidStoredFile();
        file.setAgent(agent);
        file.setFileCategory(FileCategory.PROFILE_PICTURE);
        repository.save(file);

        Optional<StoredFile> retrieved = repository.findByAgentIdAndFileCategory(agent.getId(), FileCategory.PROFILE_PICTURE);

        assertTrue(retrieved.isPresent());
        assertEquals(FileCategory.PROFILE_PICTURE, retrieved.get().getFileCategory());
    }

    @Test
    public void shouldExistsByAgentIdAndFileCategory() {
        Agent agent = saveAgent("M123");
        StoredFile file = createValidStoredFile();
        file.setAgent(agent);
        file.setFileCategory(FileCategory.PROFILE_PICTURE);
        repository.save(file);

        boolean exists = repository.existsByAgentIdAndFileCategory(agent.getId(), FileCategory.PROFILE_PICTURE);

        assertTrue(exists);
    }
}
