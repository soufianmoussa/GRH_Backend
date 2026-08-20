package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.dto.TypeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.entity.TypeCongeEntity;
import com.example.sirh.modules.leave.mapper.TypeCongeMapper;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.leave.repository.SoldeCongeRepository;
import com.example.sirh.modules.leave.repository.TypeCongeRepository;
import com.example.sirh.modules.leave.service.impl.TypeCongeServiceImpl;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Les types de congé sont administrables : on peut en ajouter librement. Le code reste
 * cependant un identifiant technique stocké dans {@code demandes_conge.type} et
 * {@code soldes_conge.type_conge} — d'où le format imposé et le refus de supprimer
 * ou de renommer un type déjà utilisé.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TypeCongeServiceImplTest {

    @Mock private TypeCongeRepository repository;
    @Mock private TypeCongeMapper mapper;
    @Mock private DemandeCongeRepository demandeCongeRepository;
    @Mock private SoldeCongeRepository soldeCongeRepository;

    @InjectMocks
    private TypeCongeServiceImpl service;

    private TypeCongeCreateUpdateRequest request(String code) {
        return TypeCongeCreateUpdateRequest.builder().code(code).label("Un libellé").build();
    }

    private void givenSaveEchoesEntity() {
        when(mapper.toEntity(any())).thenReturn(new TypeCongeEntity());
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void unNouveauTypeEstAccepte() {
        givenSaveEchoesEntity();
        when(repository.existsByCode("CONGE_FORMATION")).thenReturn(false);

        assertDoesNotThrow(() -> service.create(request("CONGE_FORMATION")));

        ArgumentCaptor<TypeCongeEntity> saved = ArgumentCaptor.forClass(TypeCongeEntity.class);
        verify(repository).save(saved.capture());
        assertEquals("CONGE_FORMATION", saved.getValue().getCode());
    }

    @Test
    void leCodeEstNormaliseEnMajusculesAvecTiretsBas() {
        givenSaveEchoesEntity();

        service.create(request("  conge formation  "));

        ArgumentCaptor<TypeCongeEntity> saved = ArgumentCaptor.forClass(TypeCongeEntity.class);
        verify(repository).save(saved.capture());
        assertEquals("CONGE_FORMATION", saved.getValue().getCode());
    }

    @Test
    void unCodeMalFormeEstRefuse() {
        // Trop court, et un code d'une seule lettre est illisible dans les données.
        assertThrows(BadRequestException.class, () -> service.create(request("M")));
        // Caractères interdits.
        assertThrows(BadRequestException.class, () -> service.create(request("CONGÉ-SPÉCIAL")));
        verify(repository, never()).save(any());
    }

    @Test
    void unCodeDejaPrisEstRefuse() {
        when(repository.existsByCode("ANNUEL")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(request("ANNUEL")));
        verify(repository, never()).save(any());
    }

    @Test
    void suppressionRefuseeQuandDesDemandesReferencentLeType() {
        TypeCongeEntity entity = new TypeCongeEntity();
        entity.setCode("ANNUEL");
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(demandeCongeRepository.existsByType("ANNUEL")).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> service.delete(1L));

        assertTrue(ex.getMessage().contains("Désactivez"), "le message doit orienter vers la désactivation");
        verify(repository, never()).deleteById(any());
    }

    @Test
    void suppressionRefuseeQuandDesSoldesReferencentLeType() {
        TypeCongeEntity entity = new TypeCongeEntity();
        entity.setCode("ANNUEL");
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(demandeCongeRepository.existsByType("ANNUEL")).thenReturn(false);
        when(soldeCongeRepository.existsByTypeConge("ANNUEL")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.delete(1L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void suppressionAutoriseeQuandLeTypeNEstPasUtilise() {
        TypeCongeEntity entity = new TypeCongeEntity();
        entity.setCode("CONGE_FORMATION");
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(demandeCongeRepository.existsByType(any())).thenReturn(false);
        when(soldeCongeRepository.existsByTypeConge(any())).thenReturn(false);

        assertDoesNotThrow(() -> service.delete(1L));
        verify(repository).deleteById(1L);
    }

    @Test
    void renommerUnCodeUtiliseEstRefusePourNePasOrphelinerLesDonnees() {
        TypeCongeEntity entity = new TypeCongeEntity();
        entity.setCode("ANNUEL");
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.existsByCode("CONGE_ANNUEL")).thenReturn(false);
        when(demandeCongeRepository.existsByType("ANNUEL")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.update(1L, request("CONGE_ANNUEL")));
    }

    @Test
    void modifierUnTypeSansToucherAuCodeResteAutorise() {
        TypeCongeEntity entity = new TypeCongeEntity();
        entity.setCode("ANNUEL");
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        assertDoesNotThrow(() -> service.update(1L, request("ANNUEL")));
        // Aucun contrôle d'usage : seul un changement de code met les données en péril.
        verify(demandeCongeRepository, never()).existsByType(any());
    }
}
