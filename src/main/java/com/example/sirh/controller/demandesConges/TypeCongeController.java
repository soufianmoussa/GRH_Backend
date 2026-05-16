package com.example.sirh.controller.demandesConges;

import com.example.sirh.dto.demandesConges.TypeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.TypeCongeDto;
import com.example.sirh.service.demandesConges.TypeCongeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/types-conge")
@RequiredArgsConstructor
public class TypeCongeController {

    private final TypeCongeService typeCongeService;

    /** Returns all types (admin) or only active types (agent/responsable). */
    @GetMapping
    public ResponseEntity<List<TypeCongeDto>> findAll(@RequestParam(required = false) Boolean activeOnly) {
        if (Boolean.TRUE.equals(activeOnly)) {
            return ResponseEntity.ok(typeCongeService.findActive());
        }
        return ResponseEntity.ok(typeCongeService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TypeCongeDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(typeCongeService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<TypeCongeDto> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(typeCongeService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<TypeCongeDto> create(@RequestBody @Valid TypeCongeCreateUpdateRequest request) {
        return ResponseEntity.ok(typeCongeService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TypeCongeDto> update(@PathVariable Long id,
                                                @RequestBody @Valid TypeCongeCreateUpdateRequest request) {
        return ResponseEntity.ok(typeCongeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        typeCongeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
