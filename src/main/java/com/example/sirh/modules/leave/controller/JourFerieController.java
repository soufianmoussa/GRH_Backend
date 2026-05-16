package com.example.sirh.modules.leave.controller;

import com.example.sirh.modules.leave.dto.JourFerieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.JourFerieDto;
import com.example.sirh.modules.leave.service.JourFerieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jours-feries")
@RequiredArgsConstructor
public class JourFerieController {

    private final JourFerieService jourFerieService;

    @GetMapping
    public ResponseEntity<List<JourFerieDto>> findAll(@RequestParam(required = false) Integer year) {
        if (year != null) {
            return ResponseEntity.ok(jourFerieService.findByYear(year));
        }
        return ResponseEntity.ok(jourFerieService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JourFerieDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(jourFerieService.findById(id));
    }

    @PostMapping
    public ResponseEntity<JourFerieDto> create(@RequestBody @Valid JourFerieCreateUpdateRequest request) {
        return ResponseEntity.ok(jourFerieService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JourFerieDto> update(@PathVariable Long id,
                                                @RequestBody @Valid JourFerieCreateUpdateRequest request) {
        return ResponseEntity.ok(jourFerieService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        jourFerieService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
