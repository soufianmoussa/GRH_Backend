package com.example.sirh.controller.distinctionsHonorifiques;

import com.example.sirh.criteria.distinctionsHonorifiques.DistinctionHonorifiqueCriteria;
import com.example.sirh.dto.distinctionsHonorifiques.DistinctionHonorifiqueDto;
import com.example.sirh.service.distinctionsHonorifiques.DistinctionHonorifiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/distinctions")
@RequiredArgsConstructor
public class DistinctionHonorifiqueController {

    private final DistinctionHonorifiqueService service;

    @GetMapping
    public List<DistinctionHonorifiqueDto> getAll(DistinctionHonorifiqueCriteria criteria) {
        return service.findAll(criteria);
    }

    @GetMapping("/{id}")
    public DistinctionHonorifiqueDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public DistinctionHonorifiqueDto create(
            @RequestBody DistinctionHonorifiqueDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public DistinctionHonorifiqueDto update(
            @PathVariable Long id,
            @RequestBody DistinctionHonorifiqueDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}