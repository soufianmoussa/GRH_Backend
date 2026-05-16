package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.dto.AdjustSoldeRequest;
import com.example.sirh.modules.leave.dto.AgentSoldeSummaryDto;
import com.example.sirh.modules.leave.dto.HistoriqueSoldeCongeDto;
import com.example.sirh.modules.leave.dto.InitializeSoldeRequest;
import com.example.sirh.modules.leave.dto.SoldeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.SoldeCongeDto;
import com.example.sirh.modules.leave.enums.LeaveType;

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
