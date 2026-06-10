package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.criteria.PosteCriteria;
import com.example.sirh.modules.organization.dto.PosteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.PosteDto;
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

    /** Archive (soft-delete) le poste : pose sa date d'archivage. */
    PosteDto archive(Long id);

    /** Réactive un poste archivé. */
    PosteDto restore(Long id);
}
