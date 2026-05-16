package com.example.sirh.service.demandesConges;

import com.example.sirh.auth.service.ISecurityScopeService;
import com.example.sirh.dto.demandesConges.DemandeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.DemandeCongeDto;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.demandesConges.DemandeCongeEntity;
import com.example.sirh.entity.demandesConges.TypeCongeEntity;
import com.example.sirh.enums.LeaveStatus;
import com.example.sirh.enums.LeaveType;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.demandesConges.DemandeCongeMapper;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.demandesConges.DemandeCongeRepository;
import com.example.sirh.repository.demandesConges.HistoriqueSoldeCongeRepository;
import com.example.sirh.repository.demandesConges.SoldeCongeRepository;
import com.example.sirh.repository.demandesConges.TypeCongeRepository;
import com.example.sirh.service.demandesConges.impl.DemandeCongeServiceImpl;
import com.example.sirh.service.holidays.WorkingDaysCalculator;
import com.example.sirh.modules.documents.service.MinioStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DemandeCongeServiceTest {

    @Mock private DemandeCongeRepository demandeCongeRepository;
    @Mock private SoldeCongeRepository soldeCongeRepository;
    @Mock private HistoriqueSoldeCongeRepository historiqueSoldeRepository;
    @Mock private TypeCongeRepository typeCongeRepository;
    @Mock private AgentRepository agentRepository;
    @Mock private MinioStorageService minioStorageService;
    @Mock private WorkingDaysCalculator workingDaysCalculator;
    @Mock private DemandeCongeMapper mapper;
    @Mock private ISecurityScopeService scopeService;

    @InjectMocks
    private DemandeCongeServiceImpl service;

    private DemandeCongeEntity entity;
    private Agent agent;
    private DemandeCongeDto dto;
    private DemandeCongeCreateUpdateRequest request;
    private TypeCongeEntity typeConfig;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);
        agent.setMatricule("12345");

        entity = new DemandeCongeEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setType(LeaveType.ANNUEL);
        entity.setStatut(LeaveStatus.EN_ATTENTE);
        entity.setDateDebut(LocalDate.now().plusDays(5));
        entity.setDateFin(LocalDate.now().plusDays(10));
        entity.setDuree(5);

        dto = new DemandeCongeDto();
        dto.setId(1L);
        dto.setType(LeaveType.ANNUEL);

        request = new DemandeCongeCreateUpdateRequest();
        request.setAgentId(1L);
        request.setType(LeaveType.ANNUEL);
        request.setDateDebut(LocalDate.now().plusDays(5));
        request.setDateFin(LocalDate.now().plusDays(10));

        typeConfig = new TypeCongeEntity();
        typeConfig.setCode("ANNUEL");
        typeConfig.setDeductible(false);
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(demandeCongeRepository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(scopeService).requireOwnershipByAgentId(1L);
        when(mapper.toDto(entity)).thenReturn(dto);

        DemandeCongeDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals(LeaveType.ANNUEL, result.getType());
        verify(demandeCongeRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(demandeCongeRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Demande de conge introuvable, id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        doNothing().when(scopeService).requireOwnershipByAgentId(1L);
        when(typeCongeRepository.findByCode("ANNUEL")).thenReturn(Optional.of(typeConfig));
        when(workingDaysCalculator.calculateWorkingDays(any(), any())).thenReturn(5);
        
        when(mapper.toEntity(request)).thenReturn(entity);
        when(demandeCongeRepository.save(any(DemandeCongeEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        DemandeCongeDto result = service.create(request);

        assertNotNull(result);
        assertEquals(LeaveType.ANNUEL, result.getType());
        verify(demandeCongeRepository, times(1)).save(any(DemandeCongeEntity.class));
    }
}
