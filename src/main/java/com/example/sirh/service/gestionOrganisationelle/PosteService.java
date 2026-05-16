package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.PosteCriteria;
import com.example.sirh.dto.gestionOrganisationelle.PosteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.PosteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PosteService {
    Page<PosteDto> findAll(PosteCriteria criteria, Pageable pageable);
    PosteDto findById(Long id);
    PosteDto create(PosteCreateUpdateRequest request);
    PosteDto update(Long id, PosteCreateUpdateRequest request);
    void delete(Long id);
    List<PosteDto> findAllNoPagination();
}
