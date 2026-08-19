package com.example.sirh.modules.agent.controller;

import com.example.sirh.modules.agent.dto.DemandeModificationDto;
import com.example.sirh.modules.agent.enums.TypeModification;
import com.example.sirh.modules.agent.service.DemandeModificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/demandes-modifications")
@RequiredArgsConstructor
public class DemandeModificationController {

    private final DemandeModificationService service;

    // ── Agent: submit a new change request ──────────────────────────────────
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DemandeModificationDto> submit(
            @RequestParam("type") TypeModification type,
            @RequestParam("payload") String payload,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(service.submit(type, payload, file));
    }

    // ── Agent: my requests ──────────────────────────────────────────────────
    @GetMapping("/me")
    public ResponseEntity<List<DemandeModificationDto>> myRequests() {
        return ResponseEntity.ok(service.findByCurrentAgent());
    }

    // ── Admin: list all pending ─────────────────────────────────────────────
    @GetMapping("/pending")
    public ResponseEntity<List<DemandeModificationDto>> pending() {
        return ResponseEntity.ok(service.findPending());
    }

    // ── Admin: list all ─────────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<DemandeModificationDto>> all() {
        return ResponseEntity.ok(service.findAll());
    }

    // ── Admin: get one by id ────────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<DemandeModificationDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    // ── Admin: relancer la vérification OCR du justificatif ─────────────────
    @PostMapping("/{id}/verify")
    public ResponseEntity<DemandeModificationDto> verify(@PathVariable Long id) {
        return ResponseEntity.ok(service.verifyDocument(id));
    }

    // ── Admin: approve ──────────────────────────────────────────────────────
    @PutMapping("/{id}/approve")
    public ResponseEntity<DemandeModificationDto> approve(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String commentaire = body != null ? body.get("commentaire") : null;
        return ResponseEntity.ok(service.approve(id, commentaire));
    }

    // ── Admin: reject ───────────────────────────────────────────────────────
    @PutMapping("/{id}/reject")
    public ResponseEntity<DemandeModificationDto> reject(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String commentaire = body != null ? body.get("commentaire") : null;
        return ResponseEntity.ok(service.reject(id, commentaire));
    }
}
