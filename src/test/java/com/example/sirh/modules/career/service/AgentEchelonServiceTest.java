package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.dto.AgentEchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AgentEchelonDto;
import com.example.sirh.modules.career.entity.AgentEchelonEntity;
import com.example.sirh.modules.career.entity.EchelonEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.career.mapper.AgentEchelonMapper;
import com.example.sirh.modules.career.repository.AgentEchelonRepository;
import com.example.sirh.modules.career.repository.EchelonRepository;
import com.example.sirh.modules.career.service.impl.AgentEchelonServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AgentEchelonServiceTest {

    @Mock
    private AgentEchelonRepository repository;

    @Mock
    private EchelonRepository echelonRepository;

    @Mock
    private AgentEchelonMapper mapper;

    @InjectMocks
    private AgentEchelonServiceImpl service;

    private AgentEchelonEntity entity;
    private AgentEchelonCreateUpdateRequest request;
    private AgentEchelonDto dto;
    private EchelonEntity echelonEntity;

    @BeforeEach
    void setUp() {
        echelonEntity = new EchelonEntity();
        echelonEntity.setId(1L);
        echelonEntity.setEchelon("TestEchelon");

        entity = new AgentEchelonEntity();
        entity.setId(1L);
        entity.setMatricule("MAT123");
        entity.setEchelon(echelonEntity);

        request = new AgentEchelonCreateUpdateRequest();
        request.setMatricule("MAT123");
        request.setEchelonId(1L);

        dto = new AgentEchelonDto();
        dto.setId(1L);
        dto.setMatricule("MAT123");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        AgentEchelonDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("MAT123", result.getMatricule());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("AgentEchelon not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(echelonRepository.findById(1L)).thenReturn(Optional.of(echelonEntity));
        when(repository.save(any(AgentEchelonEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        AgentEchelonDto result = service.create(request);

        assertNotNull(result);
        assertEquals("MAT123", result.getMatricule());
        verify(repository, times(1)).save(any(AgentEchelonEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(echelonRepository.findById(1L)).thenReturn(Optional.of(echelonEntity));
        doNothing().when(mapper).updateEntityFromRequest(any(AgentEchelonCreateUpdateRequest.class), any(AgentEchelonEntity.class));
        when(repository.save(any(AgentEchelonEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        AgentEchelonDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("MAT123", result.getMatricule());
        verify(repository, times(1)).save(any(AgentEchelonEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
