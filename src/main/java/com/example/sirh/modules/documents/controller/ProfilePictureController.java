package com.example.sirh.modules.documents.controller;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.documents.service.ProfilePictureService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/agents/{agentId}/profile-picture")
@RequiredArgsConstructor
public class ProfilePictureController {

    private final ProfilePictureService profilePictureService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StoredFileDto> upload(
            @PathVariable Long agentId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(profilePictureService.upload(agentId, file));
    }

    @GetMapping
    public ResponseEntity<StoredFileDto> get(@PathVariable Long agentId) {
        return ResponseEntity.ok(profilePictureService.get(agentId));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable Long agentId) {
        profilePictureService.delete(agentId);
        return ResponseEntity.noContent().build();
    }
}
