package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.dto.GradeCreateUpdateRequest;
import com.example.sirh.modules.career.dto.GradeDto;
import com.example.sirh.modules.career.service.GradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService service;

    @GetMapping
    public Page<GradeDto> getAll(@RequestParam(required = false) String search,
                                 @RequestParam(required = false) Boolean active,
                                 Pageable pageable) {
        return service.findAll(search, active, pageable);
    }

    @GetMapping("/{id}")
    public GradeDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public GradeDto create(@Valid @RequestBody GradeCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public GradeDto update(@PathVariable Long id, @Valid @RequestBody GradeCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
