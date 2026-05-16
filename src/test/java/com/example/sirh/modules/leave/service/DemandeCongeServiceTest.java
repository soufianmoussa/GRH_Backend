package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.leave.dto.DemandeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.DemandeCongeDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.entity.DemandeCongeEntity;
import com.example.sirh.modules.leave.entity.TypeCongeEntity;
import com.example.sirh.modules.leave.enums.LeaveStatus;
import com.example.sirh.modules.leave.enums.LeaveType;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.leave.mapper.DemandeCongeMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.leave.repository.HistoriqueSoldeCongeRepository;
import com.example.sirh.modules.leave.repository.SoldeCongeRepository;
import com.example.sirh.modules.leave.repository.TypeCongeRepository;
import com.example.sirh.modules.leave.service.impl.DemandeCongeServiceImpl;
import com.example.sirh.modules.leave.service.WorkingDaysCalculator;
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
