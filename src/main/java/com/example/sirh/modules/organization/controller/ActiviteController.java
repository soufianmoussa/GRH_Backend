package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.criteria.ActiviteCriteria;
import com.example.sirh.modules.organization.dto.ActiviteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.ActiviteDTO;
import com.example.sirh.modules.organization.service.ActiviteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activites")
@RequiredArgsConstructor
public class ActiviteController {

    private final ActiviteService activiteService;

    @PostMapping
    public ResponseEntity<ActiviteDTO> create(
            @Valid @RequestBody ActiviteCreateUpdateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(activiteService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActiviteDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ActiviteCreateUpdateRequest request) {
        return ResponseEntity.ok(activiteService.update(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActiviteDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(activiteService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<ActiviteDTO>> findAll() {
        return ResponseEntity.ok(activiteService.findAll());
    }

    @GetMapping("/by-poste-travail/{posteTravailId}")
    public ResponseEntity<List<ActiviteDTO>> findByPosteTravail(
            @PathVariable Long posteTravailId) {
        return ResponseEntity.ok(activiteService.findByPosteTravailId(posteTravailId));
    }

    @PostMapping("/search")
    public ResponseEntity<List<ActiviteDTO>> search(
            @RequestBody ActiviteCriteria criteria) {
        return ResponseEntity.ok(activiteService.search(criteria));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        activiteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
