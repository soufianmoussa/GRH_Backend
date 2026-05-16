package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.dto.MouvementDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.career.entity.Mouvement;
import com.example.sirh.modules.career.enums.TypeActe;
import com.example.sirh.shared.exception.InvalidMouvementDateException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.career.mapper.MouvementMapper;
import com.example.sirh.modules.career.repository.MouvementRepository;
import com.example.sirh.modules.career.service.impl.MouvementServiceImpl;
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
public class MouvementServiceTest {

    @Mock
    private MouvementRepository mouvementRepository;

    @Mock
    private MouvementMapper mouvementMapper;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private ISecurityScopeService securityScopeService;

    @InjectMocks
    private MouvementServiceImpl mouvementService;

    private MouvementDto mouvementDto;
    private Mouvement mouvementEntity;

    @BeforeEach
    void setUp() {
        // Préparer les données de test
        mouvementDto = new MouvementDto();
        mouvementDto.setId(1L);
        mouvementDto.setAgentId(10L);
        mouvementDto.setMatricule("12345678");
        mouvementDto.setDateEffet(LocalDate.of(2023, 10, 1));
        mouvementDto.setDateFinPrevisionnelle(LocalDate.of(2023, 10, 15));
        mouvementDto.setActe("Avertissement");
        mouvementDto.setTypeActe(TypeActe.SA); // Type Sanction en exemple

        Agent mockAgent = new Agent();
        mockAgent.setId(10L);
        mockAgent.setMatricule("12345678");

        mouvementEntity = Mouvement.builder()
                .id(1L)
                .agent(mockAgent)
                .dateEffet(LocalDate.of(2023, 10, 1))
                .dateFinPrevisionnelle(LocalDate.of(2023, 10, 15))
                .acte("Avertissement")
                .typeActe(TypeActe.SA)
                .annule(false)
                .build();
    }

    /**
     * Test Case 1: Happy Path (Create/Save)
     */
    @Test
    void shouldSaveMouvementSuccessfully() {
        // Arrange
        when(mouvementMapper.toEntity(any(MouvementDto.class))).thenReturn(mouvementEntity);
        when(agentRepository.findById(10L)).thenReturn(Optional.of(mouvementEntity.getAgent()));
        // Lorsqu'on sauvegarde, on retourne l'entity (qui prend normalement un ID via la BDD)
        when(mouvementRepository.save(any(Mouvement.class))).thenReturn(mouvementEntity);
        when(mouvementMapper.toDto(any(Mouvement.class))).thenReturn(mouvementDto);

        // Act
        MouvementDto savedMouvement = mouvementService.save(mouvementDto);

        // Assert
        assertNotNull(savedMouvement);
        assertEquals(TypeActe.SA, savedMouvement.getTypeActe());
        assertEquals("Avertissement", savedMouvement.getActe());

        // Vérifier que repository.save() a été appelé 1 fois
        verify(mouvementRepository, times(1)).save(any(Mouvement.class));
        verify(mouvementMapper, times(1)).toEntity(mouvementDto);
        verify(mouvementMapper, times(1)).toDto(mouvementEntity);
    }

    /**
     * Test Case 2: Happy Path (Retrieve/Find)
     */
    @Test
    void shouldFindMouvementByIdSuccessfully() {
        // Arrange
        Long mouvementId = 1L;
        when(mouvementRepository.findById(mouvementId)).thenReturn(Optional.of(mouvementEntity));
        when(mouvementMapper.toDto(mouvementEntity)).thenReturn(mouvementDto);

        // Act
        MouvementDto retrievedMouvement = mouvementService.getById(mouvementId);

        // Assert
        assertNotNull(retrievedMouvement);
        assertEquals(mouvementId, retrievedMouvement.getId());
        assertEquals("12345678", retrievedMouvement.getMatricule());
        assertEquals(10L, retrievedMouvement.getAgentId());
        assertEquals(TypeActe.SA, retrievedMouvement.getTypeActe());

        verify(mouvementRepository, times(1)).findById(mouvementId);
    }

    /**
     * Test Case 3: Edge Case / Exception (Validation Failure)
     * Simulation d'une recherche avec un ID inexistant, provoquant une ResourceNotFoundException.
     * NB: La méthode save() actuelle de MouvementServiceImpl ne throw pas d'exception métier spécifique, 
     * on valide donc la levée de l'exception native gérée par le service.
     */
    @Test
    void shouldThrowExceptionWhenMouvementNotFoundById() {
        // Arrange
        long invalidId = 99; // Le 'int' 99 est automatiquement promu en 'long'
        when(mouvementRepository.findById(invalidId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> mouvementService.getById(invalidId)
        );

        // L'assertion reste sur "99" car c'est la valeur textuelle du nombre
        assertEquals("Mouvement not found with id 99", exception.getMessage());

        // Vérification de l'appel au repository
        verify(mouvementRepository, times(1)).findById(invalidId);
    }

    /**
     * Test Case 4: Exception sur la suppression (Delete Not Found)
     */
    @Test
    void shouldThrowExceptionWhenDeletingNonExistentMouvement() {
        // Arrange
        long invalidId = 88;
        when(mouvementRepository.existsById(invalidId)).thenReturn(false);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> mouvementService.delete(invalidId)
        );

        assertEquals("Mouvement not found with id 88", exception.getMessage());
        
        verify(mouvementRepository, times(1)).existsById(invalidId);
        // S'assurer que .deleteById n'a jamais été appelé à cause de l'exception
        verify(mouvementRepository, never()).deleteById(anyLong());
    }

    /**
     * Test Case 5: Exception when DateEffet is after DateFinPrevisionnelle
     */
    @Test
    void shouldThrowExceptionWhenDateEffetIsAfterDateFinPrevisionnelle() {
        // Arrange
        mouvementDto.setDateEffet(LocalDate.of(2023, 10, 20));
        mouvementDto.setDateFinPrevisionnelle(LocalDate.of(2023, 10, 15));

        // Act & Assert
        InvalidMouvementDateException exception = assertThrows(
                InvalidMouvementDateException.class,
                () -> mouvementService.save(mouvementDto)
        );

        assertEquals("La date d'effet doit être avant ou égale à la date de fin prévisionnelle.", exception.getMessage());
        
        // S'assurer que .save n'a jamais été appelé
        verify(mouvementRepository, never()).save(any(Mouvement.class));
    }
}
