package com.example.sirh.modules.documents.controller;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.documents.service.ActeDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Décision PDF d'un acte administratif (upload / liste / suppression). */
@RestController
@RequestMapping("/api/actes")
@RequiredArgsConstructor
public class ActeDocumentController {

    private final ActeDocumentService acteDocumentService;

    @PostMapping(value = "/{acteId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StoredFileDto> upload(@PathVariable Long acteId,
                                                @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(acteDocumentService.upload(acteId, file));
    }

    @GetMapping("/{acteId}/documents")
    public ResponseEntity<List<StoredFileDto>> getByActe(@PathVariable Long acteId) {
        return ResponseEntity.ok(acteDocumentService.getByActe(acteId));
    }

    @DeleteMapping("/documents/{fileId}")
    public ResponseEntity<Void> delete(@PathVariable Long fileId) {
        acteDocumentService.delete(fileId);
        return ResponseEntity.noContent().build();
    }
}
