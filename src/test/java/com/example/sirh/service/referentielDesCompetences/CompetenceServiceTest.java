package com.example.sirh.service.referentielDesCompetences;


import com.example.sirh.service.referentielDesCompetences.impl.CompetenceServiceImpl;
import com.example.sirh.dto.referentielDesCompetences.CompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.CompetenceDto;
import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.referentielDesCompetences.CompetenceMapper;
import com.example.sirh.repository.referentielDesCompetences.CompetenceRepository;
import com.example.sirh.repository.referentielDesCompetences.GroupeCompetenceRepository;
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
public class CompetenceServiceTest {

    @Mock
    private CompetenceRepository competenceRepository;

    @Mock
    private GroupeCompetenceRepository groupeRepository;

    @Mock
    private CompetenceMapper mapper;

    @InjectMocks
    private CompetenceServiceImpl competenceService;

    private CompetenceEntity competenceEntity;
    private GroupeCompetenceEntity groupeEntity;
    private CompetenceCreateUpdateRequest request;
    private CompetenceDto competenceDto;

    @BeforeEach
    void setUp() {
        groupeEntity = new GroupeCompetenceEntity();
        groupeEntity.setId(1L);
        groupeEntity.setName("IT");

        competenceEntity = CompetenceEntity.builder()
                .id(1L)
                .competence("Java")
                .description("Dev Java")
                .groupe(groupeEntity)
                .build();

        request = new CompetenceCreateUpdateRequest();
        request.setCompetence("Java");
        request.setDescription("Dev Java");
        request.setGroupeId(1L);

        competenceDto = new CompetenceDto();
        competenceDto.setId(1L);
        competenceDto.setCompetence("Java");
        competenceDto.setDescription("Dev Java");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(competenceRepository.findById(1L)).thenReturn(Optional.of(competenceEntity));
        when(mapper.toDto(competenceEntity)).thenReturn(competenceDto);

        CompetenceDto result = competenceService.findById(1L);

        assertNotNull(result);
        assertEquals("Java", result.getCompetence());
        verify(competenceRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(competenceRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> competenceService.findById(99L)
        );

        assertEquals("Competence not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateCompetenceSuccessfully() {
        when(groupeRepository.findById(1L)).thenReturn(Optional.of(groupeEntity));
        when(competenceRepository.save(any(CompetenceEntity.class))).thenReturn(competenceEntity);
        when(mapper.toDto(competenceEntity)).thenReturn(competenceDto);

        CompetenceDto result = competenceService.create(request);

        assertNotNull(result);
        assertEquals("Java", result.getCompetence());
        verify(competenceRepository, times(1)).save(any(CompetenceEntity.class));
    }

    @Test
    void shouldUpdateCompetenceSuccessfully() {
        when(competenceRepository.findById(1L)).thenReturn(Optional.of(competenceEntity));
        when(groupeRepository.findById(1L)).thenReturn(Optional.of(groupeEntity));
        doNothing().when(mapper).updateEntity(any(CompetenceEntity.class), anyString(), anyString());
        when(competenceRepository.save(any(CompetenceEntity.class))).thenReturn(competenceEntity);
        when(mapper.toDto(competenceEntity)).thenReturn(competenceDto);

        CompetenceDto result = competenceService.update(1L, request);

        assertNotNull(result);
        assertEquals("Java", result.getCompetence());
        verify(competenceRepository, times(1)).save(any(CompetenceEntity.class));
    }

    @Test
    void shouldDeleteCompetenceSuccessfully() {
        when(competenceRepository.existsById(1L)).thenReturn(true);
        doNothing().when(competenceRepository).deleteById(1L);

        competenceService.delete(1L);

        verify(competenceRepository, times(1)).deleteById(1L);
    }
}

