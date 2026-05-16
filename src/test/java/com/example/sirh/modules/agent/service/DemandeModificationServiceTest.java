package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.agent.dto.DemandeModificationDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.DemandeModification;
import com.example.sirh.modules.agent.enums.StatutModification;
import com.example.sirh.modules.agent.enums.TypeModification;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.repository.CoordonneesBancairesRepository;
import com.example.sirh.modules.agent.repository.EnfantRepository;
import com.example.sirh.modules.agent.repository.DemandeModificationRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.agent.service.impl.DemandeModificationServiceImpl;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DemandeModificationServiceTest {

    @Mock private DemandeModificationRepository repository;
    @Mock private AgentRepository agentRepository;
    @Mock private StoredFileRepository storedFileRepository;
    @Mock private CoordonneesBancairesRepository cbRepository;
    @Mock private EnfantRepository enfantRepository;
    @Mock private MinioStorageService minioStorageService;
    @Mock private ISecurityScopeService scopeService;
    @Mock private ObjectMapper objectMapper;

    @InjectMocks
    private DemandeModificationServiceImpl service;

    private DemandeModification entity;
    private Agent agent;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "bucketName", "test-bucket");

        agent = new Agent();
        agent.setId(1L);
        agent.setMatricule("12345");
        agent.setNom("Nom");
        agent.setPrenom("Prenom");

        entity = new DemandeModification();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setType(TypeModification.BANCAIRE);
        entity.setStatut(StatutModification.EN_ATTENTE);
        entity.setPayload("{}");
        entity.setDateCreation(LocalDateTime.now());
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(storedFileRepository.findByDemandeModificationId(1L)).thenReturn(Collections.emptyList());

        DemandeModificationDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals(TypeModification.BANCAIRE, result.getType());
        assertEquals(StatutModification.EN_ATTENTE, result.getStatut());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Demande introuvable id=99", exception.getMessage());
    }

    @Test
    void shouldRejectDemandeSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        User admin = new User();
        admin.setUsername("admin");
        when(scopeService.currentUser()).thenReturn(admin);
        when(storedFileRepository.findByDemandeModificationId(1L)).thenReturn(Collections.emptyList());

        DemandeModificationDto result = service.reject(1L, "Invalid doc");

        assertNotNull(result);
        assertEquals(StatutModification.REJETEE, result.getStatut());
        assertEquals("Invalid doc", result.getCommentaireAdmin());
    }
}
