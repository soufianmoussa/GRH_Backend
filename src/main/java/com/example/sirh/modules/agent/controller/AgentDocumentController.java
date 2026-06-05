package com.example.sirh.modules.agent.controller;

import com.example.sirh.modules.agent.dto.AgentDocumentCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.AgentDocumentDto;
import com.example.sirh.modules.agent.dto.AgentDocumentRejectRequest;
import com.example.sirh.modules.agent.security.AgentDocumentScopeGuard;
import com.example.sirh.modules.agent.service.AgentDocumentService;
import com.example.sirh.modules.auth.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/agent-documents")
@RequiredArgsConstructor
public class AgentDocumentController {

    private final AgentDocumentService service;
    private final AgentDocumentScopeGuard scopeGuard;

    @GetMapping("/by-agent/{agentId}")
    public List<AgentDocumentDto> getByAgent(@PathVariable Long agentId) {
        scopeGuard.assertCanAccessAgent(agentId);
        return service.findByAgentId(agentId);
    }

    @GetMapping("/{id}")
    public AgentDocumentDto getById(@PathVariable Long id) {
        scopeGuard.loadAndAssertCanAccess(id);
        return service.findById(id);
    }

    @PostMapping
    public AgentDocumentDto create(@Valid @RequestBody AgentDocumentCreateUpdateRequest request) {
        scopeGuard.assertCanAccessAgent(request.getAgentId());
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AgentDocumentDto update(@PathVariable Long id,
                                    @Valid @RequestBody AgentDocumentCreateUpdateRequest request) {
        scopeGuard.loadAndAssertCanAccess(id);
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        scopeGuard.loadAndAssertCanAccess(id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AgentDocumentDto> uploadFile(@PathVariable Long id,
                                                        @RequestPart("file") MultipartFile file) {
        scopeGuard.loadAndAssertCanAccess(id);
        return ResponseEntity.ok(service.uploadFile(id, file));
    }

    @DeleteMapping("/{id}/file")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id) {
        scopeGuard.loadAndAssertCanAccess(id);
        service.deleteFile(id);
        return ResponseEntity.noContent().build();
    }

    /** Approve a document after manual review. Admin only. */
    @PostMapping("/{id}/validate")
    public AgentDocumentDto validate(@PathVariable Long id,
                                     @AuthenticationPrincipal User currentUser) {
        scopeGuard.assertCurrentUserIsAdmin();
        return service.validate(id, currentUser != null ? currentUser.getUsername() : null);
    }

    /** Reject a document with a mandatory reason for the agent to see. Admin only. */
    @PostMapping("/{id}/reject")
    public AgentDocumentDto reject(@PathVariable Long id,
                                   @Valid @RequestBody AgentDocumentRejectRequest request,
                                   @AuthenticationPrincipal User currentUser) {
        scopeGuard.assertCurrentUserIsAdmin();
        return service.reject(id, request.getReason(),
                currentUser != null ? currentUser.getUsername() : null);
    }
}
