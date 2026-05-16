package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.criteria.PosteTravailCriteria;
import com.example.sirh.modules.organization.dto.PosteTravailDTO;
import com.example.sirh.modules.organization.service.PosteTravailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/postes")
@RequiredArgsConstructor
public class PosteTravailController {

    private final PosteTravailService posteTravailService;

    /* ================= CREATE ================= */

    @PostMapping
    public ResponseEntity<PosteTravailDTO> create(@RequestBody PosteTravailDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(posteTravailService.create(dto));
    }

    /* ================= UPDATE ================= */

    @PutMapping("/{id}")
    public ResponseEntity<PosteTravailDTO> update(
            @PathVariable Long id,
            @RequestBody PosteTravailDTO dto) {
        return ResponseEntity.ok(posteTravailService.update(id, dto));
    }

    /* ================= FIND ================= */

    @GetMapping("/{id}")
    public ResponseEntity<PosteTravailDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(posteTravailService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<PosteTravailDTO>> findAll() {
        return ResponseEntity.ok(posteTravailService.findAll());
    }

    /* ================= SEARCH ================= */

    @PostMapping("/search")
    public ResponseEntity<List<PosteTravailDTO>> search(
            @RequestBody PosteTravailCriteria criteria) {
        return ResponseEntity.ok(posteTravailService.search(criteria));
    }

    /* ================= DELETE ================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        posteTravailService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
