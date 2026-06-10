package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.criteria.PosteCriteria;
import com.example.sirh.modules.organization.dto.PosteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.PosteDto;
import com.example.sirh.modules.organization.service.PosteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gestion-organisationelle/postes")
@RequiredArgsConstructor
public class PosteController {

    private final PosteService service;

    @GetMapping
    public Page<PosteDto> getAll(PosteCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/all")
    public List<PosteDto> getAllNoPagination() {
        return service.findAllNoPagination();
    }

    @GetMapping("/{id}")
    public PosteDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public PosteDto create(@Valid @RequestBody PosteCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public PosteDto update(@PathVariable Long id,
                           @Valid @RequestBody PosteCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/archive")
    public PosteDto archive(@PathVariable Long id) {
        return service.archive(id);
    }

    @PatchMapping("/{id}/restore")
    public PosteDto restore(@PathVariable Long id) {
        return service.restore(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
