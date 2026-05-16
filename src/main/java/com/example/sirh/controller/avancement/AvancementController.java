package com.example.sirh.controller.avancement;


import com.example.sirh.criteria.avancement.AvancementCriteria;
import com.example.sirh.dto.avancement.AvancementCreateUpdateRequest;
import com.example.sirh.dto.avancement.AvancementDto;
import com.example.sirh.service.avancement.AvancementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/avancements")
@RequiredArgsConstructor
public class AvancementController {

    private final AvancementService service;

    @GetMapping
    public Page<AvancementDto> getAll(AvancementCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/me")
    public Page<AvancementDto> getMine(Pageable pageable) {
        return service.findMine(pageable);
    }

    @GetMapping("/{id}")
    public AvancementDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public AvancementDto create(@Valid @RequestBody AvancementCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AvancementDto update(@PathVariable Long id,
                                @Valid @RequestBody AvancementCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
