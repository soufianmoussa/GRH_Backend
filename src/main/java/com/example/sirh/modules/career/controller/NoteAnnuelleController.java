package com.example.sirh.modules.career.controller;


import com.example.sirh.modules.career.criteria.NoteAnnuelleCriteria;
import com.example.sirh.modules.career.dto.NoteAnnuelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.NoteAnnuelleDto;
import com.example.sirh.modules.career.service.NoteAnnuelleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes-annuelles")
@RequiredArgsConstructor
public class NoteAnnuelleController {

    private final NoteAnnuelleService service;

    @GetMapping
    public Page<NoteAnnuelleDto> getAll(NoteAnnuelleCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public NoteAnnuelleDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public NoteAnnuelleDto create(@Valid @RequestBody NoteAnnuelleCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public NoteAnnuelleDto update(@PathVariable Long id,
                                  @Valid @RequestBody NoteAnnuelleCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
