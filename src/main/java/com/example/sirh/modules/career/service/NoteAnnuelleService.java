package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.criteria.NoteAnnuelleCriteria;
import com.example.sirh.modules.career.dto.NoteAnnuelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.NoteAnnuelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NoteAnnuelleService {

    Page<NoteAnnuelleDto> findAll(NoteAnnuelleCriteria criteria, Pageable pageable);

    NoteAnnuelleDto findById(Long id);

    NoteAnnuelleDto create(NoteAnnuelleCreateUpdateRequest request);

    NoteAnnuelleDto update(Long id, NoteAnnuelleCreateUpdateRequest request);

    void delete(Long id);
}
