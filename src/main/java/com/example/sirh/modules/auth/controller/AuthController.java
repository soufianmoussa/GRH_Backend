package com.example.sirh.modules.auth.controller;

import com.example.sirh.modules.auth.dto.*;
import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.service.IAuthService;
import com.example.sirh.modules.onboarding.repository.OnboardingProcessRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;
    private final OnboardingProcessRepository onboardingProcessRepository;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request, HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.login(request, httpRequest));
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> register(@RequestBody @Valid RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("Utilisateur créé avec succès.");
    }

    @GetMapping("/me")
    public ResponseEntity<UserInfoResponse> me(@AuthenticationPrincipal User currentUser) {
        List<String> roleNames = currentUser.getRoles().stream()
                .map(Role::name)
                .toList();

        return ResponseEntity.ok(new UserInfoResponse(
                currentUser.getId(),
                currentUser.getUsername(),
                roleNames,
                currentUser.getMatricule(),
                currentUser.getAgent() != null ? currentUser.getAgent().getId() : null,
                onboardingStatus(currentUser)
        ));
    }

    @PutMapping("/password")
    public ResponseEntity<String> changePassword(
            @AuthenticationPrincipal User currentUser,
            @RequestBody @Valid ChangePasswordRequest request,
            HttpServletRequest httpRequest) {

        authService.changePassword(
                currentUser.getUsername(),
                request.currentPassword(),
                request.newPassword(),
                httpRequest
        );

        return ResponseEntity.ok("Mot de passe modifié avec succès.");
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody @Valid RefreshTokenRequest request, HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.refreshToken(request, httpRequest));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@AuthenticationPrincipal User currentUser, HttpServletRequest httpRequest) {
        if (currentUser != null) {
            authService.logout(currentUser.getUsername(), httpRequest);
        }
        return ResponseEntity.ok("Déconnecté avec succès.");
    }

    private String onboardingStatus(User user) {
        if (user.getAgent() == null) {
            return null;
        }
        return onboardingProcessRepository.findByAgent_Id(user.getAgent().getId())
                .map(process -> process.getStatus().name())
                .orElse(null);
    }
}
