package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.AffectationAgentPosteCriteria;
import com.example.sirh.dto.gestionOrganisationelle.AffectationAgentPosteCreateRequest;
import com.example.sirh.dto.gestionOrganisationelle.AffectationAgentPosteDto;
import com.example.sirh.dto.gestionOrganisationelle.AffectationAgentPosteUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.CloseAffectationRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.sirh.dto.agent.AgentDTO;
import com.example.sirh.dto.gestionOrganisationelle.PosteDto;

import java.util.List;
import java.util.Map;

public interface AffectationAgentPosteService {

    AffectationAgentPosteDto create(AffectationAgentPosteCreateRequest request);

    AffectationAgentPosteDto update(Long id, AffectationAgentPosteUpdateRequest request);

    AffectationAgentPosteDto close(Long id, CloseAffectationRequest request);

    AffectationAgentPosteDto findById(Long id);

    Page<AffectationAgentPosteDto> findAll(AffectationAgentPosteCriteria criteria, Pageable pageable);

    List<AffectationAgentPosteDto> findByAgent(Long agentId);

    List<AffectationAgentPosteDto> findByPoste(Long posteId);

    void delete(Long id);

    Map<String, Long> getStats();

    void clotureExpiredAffectations();

    List<AgentDTO> findAvailableAgents();

    List<PosteDto> findAvailablePostes();
}
