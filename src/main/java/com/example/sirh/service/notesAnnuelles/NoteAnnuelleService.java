package com.example.sirh.service.notesAnnuelles;

import com.example.sirh.criteria.notesAnnuelles.NoteAnnuelleCriteria;
import com.example.sirh.dto.notesAnnuelles.NoteAnnuelleCreateUpdateRequest;
import com.example.sirh.dto.notesAnnuelles.NoteAnnuelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NoteAnnuelleService {

    Page<NoteAnnuelleDto> findAll(NoteAnnuelleCriteria criteria, Pageable pageable);

    NoteAnnuelleDto findById(Long id);

    NoteAnnuelleDto create(NoteAnnuelleCreateUpdateRequest request);

    NoteAnnuelleDto update(Long id, NoteAnnuelleCreateUpdateRequest request);

    void delete(Long id);
}
