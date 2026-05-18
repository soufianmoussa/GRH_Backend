package com.example.sirh.modules.skills.service;

import com.example.sirh.modules.skills.dto.CompetenceNotationCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.CompetenceNotationDto;

import java.util.List;

public interface CompetenceNotationService {
    CompetenceNotationDto saveNotation(CompetenceNotationCreateUpdateRequest request);
    List<CompetenceNotationDto> getNotationsByAgent(Long agentId);
    void deleteNotation(Long id);
}
