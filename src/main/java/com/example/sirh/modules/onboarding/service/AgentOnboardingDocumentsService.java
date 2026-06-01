package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.agent.dto.AgentDocumentDto;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.onboarding.dto.OnboardingCinRequest;
import com.example.sirh.modules.onboarding.dto.OnboardingDiplomeRequest;
import com.example.sirh.modules.onboarding.dto.OnboardingDocumentsBundleDto;
import com.example.sirh.modules.onboarding.dto.OnboardingFormationRequest;
import com.example.sirh.modules.training.dto.FormationDto;
import org.springframework.web.multipart.MultipartFile;

public interface AgentOnboardingDocumentsService {

    OnboardingDocumentsBundleDto getMyBundle(User currentUser);

    AgentDocumentDto saveMyCin(OnboardingCinRequest request, User currentUser);

    AgentDocumentDto uploadMyCinScan(MultipartFile file, User currentUser);

    DiplomeDto createMyDiplome(OnboardingDiplomeRequest request, User currentUser);

    DiplomeDto updateMyDiplome(Long diplomeId, OnboardingDiplomeRequest request, User currentUser);

    DiplomeDto uploadMyDiplomeScan(Long diplomeId, MultipartFile file, User currentUser);

    void deleteMyDiplome(Long diplomeId, User currentUser);

    FormationDto createMyFormation(OnboardingFormationRequest request, User currentUser);

    FormationDto updateMyFormation(Long formationId, OnboardingFormationRequest request, User currentUser);

    FormationDto uploadMyFormationCertificate(Long formationId, MultipartFile file, User currentUser);

    void deleteMyFormation(Long formationId, User currentUser);
}
