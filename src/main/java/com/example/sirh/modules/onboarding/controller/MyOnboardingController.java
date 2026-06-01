package com.example.sirh.modules.onboarding.controller;

import com.example.sirh.modules.agent.dto.AgentCreateRequest;
import com.example.sirh.modules.agent.dto.AgentDocumentDto;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.onboarding.dto.OnboardingCinRequest;
import com.example.sirh.modules.onboarding.dto.OnboardingDetailDto;
import com.example.sirh.modules.onboarding.dto.OnboardingDiplomeRequest;
import com.example.sirh.modules.onboarding.dto.OnboardingDocumentsBundleDto;
import com.example.sirh.modules.onboarding.dto.OnboardingFormationRequest;
import com.example.sirh.modules.onboarding.service.AgentOnboardingDocumentsService;
import com.example.sirh.modules.onboarding.service.OnboardingService;
import com.example.sirh.modules.training.dto.FormationDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/me/onboarding")
@RequiredArgsConstructor
public class MyOnboardingController {

    private final OnboardingService onboardingService;
    private final AgentOnboardingDocumentsService documentsService;

    @GetMapping
    public OnboardingDetailDto getMine(@AuthenticationPrincipal User currentUser) {
        return onboardingService.findMine(currentUser);
    }

    // Profile updates from the agent wizard are partial (step-by-step).
    // Strict bean validation (e.g. @NotBlank cin, @Size iban) would reject
    // intermediate saves before the user reaches the CIN / banking steps.
    // The /submit endpoint performs the final, strict validation.
    @PutMapping("/profile")
    public OnboardingDetailDto updateProfile(@RequestBody AgentCreateRequest request,
                                             @AuthenticationPrincipal User currentUser) {
        return onboardingService.updateMyProfile(request, currentUser);
    }

    @PostMapping(value = "/documents/{documentId}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OnboardingDetailDto uploadDocument(@PathVariable Long documentId,
                                              @RequestPart("file") MultipartFile file,
                                              @AuthenticationPrincipal User currentUser) {
        return onboardingService.uploadMyDocument(documentId, file, currentUser);
    }

    @PostMapping("/submit")
    public OnboardingDetailDto submit(@AuthenticationPrincipal User currentUser) {
        return onboardingService.submitMine(currentUser);
    }

    // ---- Documents wizard ----

    @GetMapping("/my-documents")
    public OnboardingDocumentsBundleDto getMyDocuments(@AuthenticationPrincipal User currentUser) {
        return documentsService.getMyBundle(currentUser);
    }

    @PostMapping("/cin")
    public AgentDocumentDto saveCin(@Valid @RequestBody OnboardingCinRequest request,
                                    @AuthenticationPrincipal User currentUser) {
        return documentsService.saveMyCin(request, currentUser);
    }

    @PostMapping(value = "/cin/scan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AgentDocumentDto uploadCinScan(@RequestPart("file") MultipartFile file,
                                          @AuthenticationPrincipal User currentUser) {
        return documentsService.uploadMyCinScan(file, currentUser);
    }

    @PostMapping("/diplomes")
    public DiplomeDto createDiplome(@Valid @RequestBody OnboardingDiplomeRequest request,
                                    @AuthenticationPrincipal User currentUser) {
        return documentsService.createMyDiplome(request, currentUser);
    }

    @PutMapping("/diplomes/{id}")
    public DiplomeDto updateDiplome(@PathVariable Long id,
                                    @Valid @RequestBody OnboardingDiplomeRequest request,
                                    @AuthenticationPrincipal User currentUser) {
        return documentsService.updateMyDiplome(id, request, currentUser);
    }

    @PostMapping(value = "/diplomes/{id}/scan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DiplomeDto uploadDiplomeScan(@PathVariable Long id,
                                        @RequestPart("file") MultipartFile file,
                                        @AuthenticationPrincipal User currentUser) {
        return documentsService.uploadMyDiplomeScan(id, file, currentUser);
    }

    @DeleteMapping("/diplomes/{id}")
    public ResponseEntity<Void> deleteDiplome(@PathVariable Long id,
                                              @AuthenticationPrincipal User currentUser) {
        documentsService.deleteMyDiplome(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/formations")
    public FormationDto createFormation(@Valid @RequestBody OnboardingFormationRequest request,
                                        @AuthenticationPrincipal User currentUser) {
        return documentsService.createMyFormation(request, currentUser);
    }

    @PutMapping("/formations/{id}")
    public FormationDto updateFormation(@PathVariable Long id,
                                        @Valid @RequestBody OnboardingFormationRequest request,
                                        @AuthenticationPrincipal User currentUser) {
        return documentsService.updateMyFormation(id, request, currentUser);
    }

    @PostMapping(value = "/formations/{id}/certificate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FormationDto uploadFormationCertificate(@PathVariable Long id,
                                                   @RequestPart("file") MultipartFile file,
                                                   @AuthenticationPrincipal User currentUser) {
        return documentsService.uploadMyFormationCertificate(id, file, currentUser);
    }

    @DeleteMapping("/formations/{id}")
    public ResponseEntity<Void> deleteFormation(@PathVariable Long id,
                                                @AuthenticationPrincipal User currentUser) {
        documentsService.deleteMyFormation(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
