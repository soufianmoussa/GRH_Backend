package com.example.sirh.service.referentielDesCompetences;

import com.example.sirh.dto.referentielDesCompetences.CompetenceNotationCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.CompetenceNotationDto;

import java.util.List;

public interface CompetenceNotationService {
    CompetenceNotationDto saveNotation(CompetenceNotationCreateUpdateRequest request);
    List<CompetenceNotationDto> getNotationsByAgent(Long agentId);
    void deleteNotation(Long id);
}
