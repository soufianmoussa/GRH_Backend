package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.agent.dto.AgentDTO;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.mapper.AgentMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.leave.repository.HistoriqueSoldeCongeRepository;
import com.example.sirh.modules.leave.repository.SoldeCongeRepository;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.ResponsableUniteRepository;
import com.example.sirh.modules.career.repository.MouvementRepository;
import com.example.sirh.modules.skills.repository.CompetenceNotationRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.agent.repository.AdresseRepository;
import com.example.sirh.modules.agent.repository.AgentDocumentRepository;
import com.example.sirh.modules.agent.repository.ConjointRepository;
import com.example.sirh.modules.agent.repository.CoordonneesBancairesRepository;
import com.example.sirh.modules.agent.repository.CoordonneesProfessionnellesRepository;
import com.example.sirh.modules.agent.repository.EnfantRepository;
import com.example.sirh.modules.auth.repository.UserRepository;
import com.example.sirh.modules.agent.service.impl.AgentServiceImpl;
import com.example.sirh.modules.leave.service.SoldeCongeInitializationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AgentServiceTest {

    @Mock private AgentRepository agentRepository;
    @Mock private AgentMapper agentMapper;
    @Mock private ISecurityScopeService scopeService;
    @Mock private SoldeCongeInitializationService soldeInitializationService;
    @Mock private AffectationAgentPosteRepository affectationRepository;
    @Mock private ResponsableUniteRepository responsableUniteRepository;
    @Mock private DemandeCongeRepository demandeCongeRepository;
    @Mock private SoldeCongeRepository soldeCongeRepository;
    @Mock private HistoriqueSoldeCongeRepository historiqueSoldeRepository;
    @Mock private MouvementRepository mouvementRepository;
    @Mock private CompetenceNotationRepository competenceNotationRepository;
    @Mock private StoredFileRepository storedFileRepository;
    @Mock private AgentDocumentRepository agentDocumentRepository;
    @Mock private AdresseRepository adresseRepository;
    @Mock private CoordonneesBancairesRepository coordonneesBancairesRepository;
    @Mock private CoordonneesProfessionnellesRepository coordonneesProfessionnellesRepository;
    @Mock private ConjointRepository conjointRepository;
    @Mock private EnfantRepository enfantRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private AgentServiceImpl service;

    private Agent entity;
    private AgentDTO dto;

    @BeforeEach
    void setUp() {
        entity = new Agent();
        entity.setId(1L);
        entity.setMatricule("12345");
        entity.setNom("Test Nom");
        entity.setPrenom("Test Prenom");

        dto = new AgentDTO(
                1L, // id
                "12345", // matricule
                null, // dateTutorat
                null, // numEnfant
                "Test Nom", // nom
                "Test Prenom", // prenom
                null, // sexe
                null, // dateNaissance
                null, // nomTuteurAr
                null, // prenomTuteurAr
                null, // cin
                null, // pprTuteur
                null, // adresse
                null, // codePostal
                null // ville
        );
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(agentMapper.toDto(entity)).thenReturn(dto);
        when(adresseRepository.findAllByAgent_IdInOrderByAgent_IdAscTypeAscIdAsc(List.of(1L)))
                .thenReturn(Collections.emptyList());
        doNothing().when(scopeService).requireOwnershipByAgentId(1L);

        AgentDTO result = service.findById(1L);

        assertNotNull(result);
        assertEquals("12345", result.matricule());
        verify(agentRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(agentRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Agent not found with id 99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(agentRepository.existsByMatricule("12345")).thenReturn(false);
        when(agentRepository.existsByCin(any())).thenReturn(false);
        when(agentMapper.toEntity(dto)).thenReturn(entity);
        when(agentRepository.save(any(Agent.class))).thenReturn(entity);
        when(agentMapper.toDto(entity)).thenReturn(dto);

        AgentDTO result = service.create(dto);

        assertNotNull(result);
        assertEquals("12345", result.matricule());
        verify(agentRepository, times(1)).save(any(Agent.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(affectationRepository.existsByAgentIdAndStatut(eq(1L), any())).thenReturn(false);
        when(userRepository.findByAgentId(1L)).thenReturn(Collections.emptyList());

        service.delete(1L);

        verify(agentRepository, times(1)).delete(entity);
        verify(storedFileRepository, times(1)).deleteAllByAgentId(1L);
        verify(soldeCongeRepository, times(1)).deleteAllByAgentId(1L);
    }
}
