package com.example.sirh.service.demandesConges;

import com.example.sirh.dto.demandesConges.AdjustSoldeRequest;
import com.example.sirh.dto.demandesConges.AgentSoldeSummaryDto;
import com.example.sirh.dto.demandesConges.HistoriqueSoldeCongeDto;
import com.example.sirh.dto.demandesConges.InitializeSoldeRequest;
import com.example.sirh.dto.demandesConges.SoldeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.SoldeCongeDto;
import com.example.sirh.enums.LeaveType;

import java.util.List;

public interface SoldeCongeService {

    SoldeCongeDto create(SoldeCongeCreateUpdateRequest request);

    SoldeCongeDto update(Long id, SoldeCongeCreateUpdateRequest request);

    SoldeCongeDto findById(Long id);

    SoldeCongeDto findByAgentAndYearAndType(Long agentId, Integer annee, LeaveType typeConge);

    List<SoldeCongeDto> findByAgent(Long agentId);

    List<SoldeCongeDto> findByAgentAndYear(Long agentId, Integer annee);

    void delete(Long id);

    // ─────────────── Admin management ───────────────

    List<AgentSoldeSummaryDto> findAgentsSoldesSummary(Integer annee, String search, Long uniteId);

    SoldeCongeDto initialize(InitializeSoldeRequest request);

    SoldeCongeDto adjust(AdjustSoldeRequest request);

    List<HistoriqueSoldeCongeDto> findHistoryByAgent(Long agentId, Integer annee);
}
