package com.example.sirh.controller.referentielDesCompetences;

import com.example.sirh.criteria.referentielDesCompetences.GroupeCompetenceCriteria;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceDto;
import com.example.sirh.service.referentielDesCompetences.GroupeCompetenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/groupes-competences")
@RequiredArgsConstructor
public class GroupeCompetenceController {

    private final GroupeCompetenceService service;

    @GetMapping
    public Page<GroupeCompetenceDto> getAll(GroupeCompetenceCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public GroupeCompetenceDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public GroupeCompetenceDto create(@Valid @RequestBody GroupeCompetenceCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public GroupeCompetenceDto update(@PathVariable Long id,
                                      @Valid @RequestBody GroupeCompetenceCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
