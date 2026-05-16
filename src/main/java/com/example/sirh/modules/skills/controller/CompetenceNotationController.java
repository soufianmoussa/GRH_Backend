package com.example.sirh.modules.skills.controller;

import com.example.sirh.modules.skills.dto.CompetenceNotationCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.CompetenceNotationDto;
import com.example.sirh.modules.skills.service.CompetenceNotationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/competence-notations")
@RequiredArgsConstructor
public class CompetenceNotationController {

    private final CompetenceNotationService service;

    @PostMapping
    public ResponseEntity<CompetenceNotationDto> saveNotation(@Valid @RequestBody CompetenceNotationCreateUpdateRequest request) {
        return new ResponseEntity<>(service.saveNotation(request), HttpStatus.CREATED);
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<CompetenceNotationDto>> getNotationsByAgent(@PathVariable Long agentId) {
        return ResponseEntity.ok(service.getNotationsByAgent(agentId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotation(@PathVariable Long id) {
        service.deleteNotation(id);
        return ResponseEntity.noContent().build();
    }
}
