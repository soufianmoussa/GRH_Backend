package com.example.sirh.controller.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.PosteCriteria;
import com.example.sirh.dto.gestionOrganisationelle.PosteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.PosteDto;
import com.example.sirh.service.gestionOrganisationelle.PosteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PosteControllerTest {

    @Mock
    private PosteService posteService;

    @InjectMocks
    private PosteController posteController;

    private PosteDto posteDto;
    private PosteCreateUpdateRequest createRequest;

    @BeforeEach
    void setUp() {
        posteDto = new PosteDto();
        posteDto.setId(1L);
        posteDto.setCodeCourt("P-01");
        posteDto.setLibelleDuPoste("Poste 1");

        createRequest = new PosteCreateUpdateRequest();
        createRequest.setCodeCourt("P-01");
        createRequest.setLibelleDuPoste("Poste 1");
    }

    @Test
    void shouldGetAllPostesPaged() {
        Page<PosteDto> page = new PageImpl<>(Collections.singletonList(posteDto));
        when(posteService.findAll(any(PosteCriteria.class), any(Pageable.class))).thenReturn(page);

        Page<PosteDto> result = posteController.getAll(new PosteCriteria(), Pageable.unpaged());

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(posteService).findAll(any(PosteCriteria.class), any(Pageable.class));
    }

    @Test
    void shouldGetAllPostesNoPagination() {
        when(posteService.findAllNoPagination()).thenReturn(Collections.singletonList(posteDto));

        List<PosteDto> result = posteController.getAllNoPagination();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(posteService).findAllNoPagination();
    }

    @Test
    void shouldGetPosteById() {
        when(posteService.findById(1L)).thenReturn(posteDto);

        PosteDto result = posteController.getById(1L);

        assertNotNull(result);
        assertEquals("P-01", result.getCodeCourt());
        verify(posteService).findById(1L);
    }

    @Test
    void shouldCreatePoste() {
        when(posteService.create(any(PosteCreateUpdateRequest.class))).thenReturn(posteDto);

        PosteDto result = posteController.create(createRequest);

        assertNotNull(result);
        assertEquals("P-01", result.getCodeCourt());
        verify(posteService).create(any(PosteCreateUpdateRequest.class));
    }

    @Test
    void shouldUpdatePoste() {
        when(posteService.update(eq(1L), any(PosteCreateUpdateRequest.class))).thenReturn(posteDto);

        PosteDto result = posteController.update(1L, createRequest);

        assertNotNull(result);
        assertEquals("P-01", result.getCodeCourt());
        verify(posteService).update(eq(1L), any(PosteCreateUpdateRequest.class));
    }

    @Test
    void shouldDeletePoste() {
        doNothing().when(posteService).delete(1L);

        posteController.delete(1L);

        verify(posteService).delete(1L);
    }
}
