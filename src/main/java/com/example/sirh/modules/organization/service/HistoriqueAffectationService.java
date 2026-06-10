package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.criteria.HistoriqueAffectationCriteria;
import com.example.sirh.modules.organization.dto.AuditCenterStatsDto;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationDto;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationTimelineDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface HistoriqueAffectationService {

    Page<HistoriqueAffectationDto> findAll(HistoriqueAffectationCriteria criteria, Pageable pageable);

    HistoriqueAffectationDto findById(Long id);

    HistoriqueAffectationDto create(HistoriqueAffectationCreateUpdateRequest request);

    HistoriqueAffectationDto update(Long id, HistoriqueAffectationCreateUpdateRequest request);

    void delete(Long id);

    AuditCenterStatsDto getStats(HistoriqueAffectationCriteria criteria);

    byte[] exportExcel(HistoriqueAffectationCriteria criteria);

    List<HistoriqueAffectationTimelineDto> getAgentTimeline(Long agentId);
}
