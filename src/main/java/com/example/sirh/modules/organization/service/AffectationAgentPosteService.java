package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.criteria.AffectationAgentPosteCriteria;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteCreateRequest;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteDto;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteUpdateRequest;
import com.example.sirh.modules.organization.dto.CloseAffectationRequest;
import com.example.sirh.modules.organization.dto.TransferAffectationRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.sirh.modules.agent.dto.AgentDTO;
import com.example.sirh.modules.organization.dto.PosteDto;

import java.util.List;
import java.util.Map;

public interface AffectationAgentPosteService {

    AffectationAgentPosteDto create(AffectationAgentPosteCreateRequest request);

    AffectationAgentPosteDto update(Long id, AffectationAgentPosteUpdateRequest request);

    AffectationAgentPosteDto close(Long id, CloseAffectationRequest request);

    /** Transfère atomiquement un agent d'un poste vers un autre (clôture + nouvelle affectation). */
    AffectationAgentPosteDto transfer(TransferAffectationRequest request);

    AffectationAgentPosteDto findById(Long id);

    Page<AffectationAgentPosteDto> findAll(AffectationAgentPosteCriteria criteria, Pageable pageable);

    List<AffectationAgentPosteDto> findByAgent(Long agentId);

    List<AffectationAgentPosteDto> findByPoste(Long posteId);

    void delete(Long id);

    Map<String, Long> getStats();

    void clotureExpiredAffectations();

    List<AgentDTO> findAvailableAgents();

    List<PosteDto> findAvailablePostes();

    /** Génère un classeur Excel (xlsx) des affectations filtrées par les mêmes critères que {@link #findAll}. */
    byte[] exportExcel(AffectationAgentPosteCriteria criteria);
}
