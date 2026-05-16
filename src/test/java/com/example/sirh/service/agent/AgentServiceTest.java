package com.example.sirh.service.agent;

import com.example.sirh.auth.service.ISecurityScopeService;
import com.example.sirh.dto.agent.AgentDTO;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.agent.AgentMapper;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.demandesConges.DemandeCongeRepository;
import com.example.sirh.repository.demandesConges.HistoriqueSoldeCongeRepository;
import com.example.sirh.repository.demandesConges.SoldeCongeRepository;
import com.example.sirh.repository.gestionOrganisationelle.AffectationAgentPosteRepository;
import com.example.sirh.repository.gestionOrganisationelle.ResponsableUniteRepository;
import com.example.sirh.repository.mouvement.MouvementRepository;
import com.example.sirh.repository.referentielDesCompetences.CompetenceNotationRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.repository.agent.AdresseRepository;
import com.example.sirh.repository.agent.ConjointRepository;
import com.example.sirh.repository.agent.CoordonneesBancairesRepository;
import com.example.sirh.repository.agent.CoordonneesProfessionnellesRepository;
import com.example.sirh.repository.agent.EnfantRepository;
import com.example.sirh.auth.repository.UserRepository;
import com.example.sirh.service.agent.impl.AgentServiceImpl;
import com.example.sirh.service.demandesConges.SoldeCongeInitializationService;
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
