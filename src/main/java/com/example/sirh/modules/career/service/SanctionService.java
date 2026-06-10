package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.criteria.SanctionCriteria;
import com.example.sirh.modules.career.dto.SanctionCreateUpdateRequest;
import com.example.sirh.modules.career.dto.SanctionDto;

import java.util.List;

/**
 * Logique métier des sanctions disciplinaires : CRUD + workflow de validation.
 * Gabarit destiné à être répliqué pour les autres types d'actes administratifs.
 */
public interface SanctionService {

    List<SanctionDto> search(SanctionCriteria criteria);

    List<SanctionDto> searchMine(SanctionCriteria criteria);

    SanctionDto getById(Long id);

    SanctionDto create(SanctionCreateUpdateRequest request);

    SanctionDto update(Long id, SanctionCreateUpdateRequest request);

    void delete(Long id);

    // ---- Workflow ----
    SanctionDto submit(Long id);

    SanctionDto validate(Long id);

    SanctionDto reject(Long id, String reason);

    SanctionDto cancel(Long id);

    SanctionDto apply(Long id);
}
