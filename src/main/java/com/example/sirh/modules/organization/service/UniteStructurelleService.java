package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.criteria.UniteStructurelleCriteria;
import com.example.sirh.modules.organization.dto.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.UniteStructurelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UniteStructurelleService {

    Page<UniteStructurelleDto> findAll(UniteStructurelleCriteria criteria, Pageable pageable);

    UniteStructurelleDto findById(Long id);

    UniteStructurelleDto create(UniteStructurelleCreateUpdateRequest request);

    UniteStructurelleDto update(Long id, UniteStructurelleCreateUpdateRequest request);

    void delete(Long id);

    /** Archive (soft-delete) l'unité : pose sa date d'archivage. */
    UniteStructurelleDto archive(Long id);

    /** Réactive une unité archivée (retire sa date d'archivage). */
    UniteStructurelleDto restore(Long id);
}