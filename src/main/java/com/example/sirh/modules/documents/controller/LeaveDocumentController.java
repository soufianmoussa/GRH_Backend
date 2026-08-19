package com.example.sirh.modules.documents.controller;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.documents.service.LeaveDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/demandes-conges")
@RequiredArgsConstructor
public class LeaveDocumentController {

    private final LeaveDocumentService leaveDocumentService;

    @PostMapping(value = "/{demandeId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StoredFileDto> upload(
            @PathVariable Long demandeId,
            @RequestParam("category") FileCategory category,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(leaveDocumentService.upload(demandeId, category, file));
    }

    @GetMapping("/{demandeId}/documents")
    public ResponseEntity<List<StoredFileDto>> getByDemande(@PathVariable Long demandeId) {
        return ResponseEntity.ok(leaveDocumentService.getByDemande(demandeId));
    }

    /** Relance la vérification OCR d'un justificatif (identité de l'agent + dates du congé). */
    @PostMapping("/documents/{fileId}/verify")
    public ResponseEntity<StoredFileDto> verify(@PathVariable Long fileId) {
        return ResponseEntity.ok(leaveDocumentService.verify(fileId));
    }

    @DeleteMapping("/documents/{fileId}")
    public ResponseEntity<Void> delete(@PathVariable Long fileId) {
        leaveDocumentService.delete(fileId);
        return ResponseEntity.noContent().build();
    }
}
