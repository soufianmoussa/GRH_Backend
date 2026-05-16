package com.example.sirh.modules.auth.controller;

import com.example.sirh.modules.auth.dto.*;
import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.service.IAccountManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/accounts")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AccountManagementController {

    private final IAccountManagementService accountManagementService;

    @GetMapping
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        return ResponseEntity.ok(accountManagementService.getAllAccounts());
    }

    @GetMapping("/search")
    public ResponseEntity<Page<AccountDTO>> searchAccounts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) Boolean locked,
            @RequestParam(required = false) Boolean linked,
            Pageable pageable) {
        return ResponseEntity.ok(accountManagementService.searchAccounts(search, role, enabled, locked, linked, pageable));
    }

    @PostMapping
    public ResponseEntity<AccountDTO> createAccount(
            @RequestBody @Valid AccountCreationRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(accountManagementService.createAccount(request, currentUser.getUsername()));
    }

    @PutMapping("/{id}/roles")
    public ResponseEntity<AccountDTO> updateRoles(
            @PathVariable Long id,
            @RequestBody @Valid RoleUpdateRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(accountManagementService.updateRoles(id, request, currentUser.getUsername()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<AccountDTO> toggleStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(accountManagementService.toggleStatus(id, enabled, currentUser.getUsername()));
    }

    @PostMapping("/{id}/unlock")
    public ResponseEntity<AccountDTO> unlockAccount(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(accountManagementService.unlockAccount(id, currentUser.getUsername()));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> resetPassword(
            @PathVariable Long id,
            @RequestBody @Valid PasswordResetRequest request,
            @AuthenticationPrincipal User currentUser) {
        accountManagementService.resetPassword(id, request, currentUser.getUsername());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/link")
    public ResponseEntity<AccountDTO> linkAgent(
            @PathVariable Long id,
            @RequestBody @Valid LinkAgentRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(accountManagementService.linkAgent(id, request, currentUser.getUsername()));
    }
}
