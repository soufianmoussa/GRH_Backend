package com.example.sirh.modules.onboarding.dto;

import com.example.sirh.modules.agent.dto.AgentDocumentDto;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.training.dto.FormationDto;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingDocumentsBundleDto {
    private AgentDocumentDto cin;
    private List<DiplomeDto> diplomes;
    private List<FormationDto> formations;
}
