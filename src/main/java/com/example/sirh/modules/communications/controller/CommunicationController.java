package com.example.sirh.modules.communications.controller;

import com.example.sirh.modules.communications.criteria.CommunicationCriteria;
import com.example.sirh.modules.communications.dto.CommunicationCreateUpdateRequest;
import com.example.sirh.modules.communications.dto.CommunicationDto;
import com.example.sirh.modules.communications.service.CommunicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/communications")
@RequiredArgsConstructor
public class CommunicationController {

    private final CommunicationService service;

    @GetMapping
    public Page<CommunicationDto> getAll(CommunicationCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public CommunicationDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public CommunicationDto create(@Valid @RequestBody CommunicationCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public CommunicationDto update(@PathVariable Long id,
                                   @Valid @RequestBody CommunicationCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
