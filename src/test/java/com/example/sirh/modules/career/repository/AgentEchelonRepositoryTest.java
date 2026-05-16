package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.AgentEchelonEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class AgentEchelonRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private AgentEchelonRepository repository;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private EchelonRepository echelonRepository;

    private com.example.sirh.modules.career.entity.EchelonEntity saveEchelon() {
        com.example.sirh.modules.career.entity.EchelonEntity echelon = new com.example.sirh.modules.career.entity.EchelonEntity();
        echelon.setEchelon("TestEchon");
        return echelonRepository.save(echelon);
    }

    @Test
    public void shouldSaveAndRetrieveAgentEchelon() {
        AgentEchelonEntity entity = new AgentEchelonEntity();
        entity.setMatricule("MAT123");
        entity.setEchelon(saveEchelon());

        AgentEchelonEntity saved = repository.save(entity);
        Optional<AgentEchelonEntity> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MAT123", retrieved.get().getMatricule());
    }

    @Test
    public void shouldDeleteAgentEchelon() {
        AgentEchelonEntity entity = new AgentEchelonEntity();
        entity.setMatricule("MATDELETE");
        entity.setEchelon(saveEchelon());
        
        AgentEchelonEntity saved = repository.save(entity);
        Long id = saved.getId();

        repository.deleteById(id);
        Optional<AgentEchelonEntity> deleted = repository.findById(id);

        assertFalse(deleted.isPresent());
    }

    @Test
    public void shouldUpdateAgentEchelon() {
        AgentEchelonEntity entity = new AgentEchelonEntity();
        entity.setMatricule("MATOLD");
        entity.setEchelon(saveEchelon());

        AgentEchelonEntity saved = repository.save(entity);

        saved.setMatricule("MATNEW");
        AgentEchelonEntity updated = repository.save(saved);
        Optional<AgentEchelonEntity> retrieved = repository.findById(updated.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("MATNEW", retrieved.get().getMatricule());
    }
}
