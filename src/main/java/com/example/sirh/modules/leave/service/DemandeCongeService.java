package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.criteria.DemandeCongeCriteria;
import com.example.sirh.modules.leave.dto.DemandeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.DemandeCongeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DemandeCongeService {

    Page<DemandeCongeDto> findAll(DemandeCongeCriteria criteria, Pageable pageable);

    DemandeCongeDto findById(Long id);

    List<DemandeCongeDto> findByAgent(Long agentId);

    DemandeCongeDto create(DemandeCongeCreateUpdateRequest request);

    DemandeCongeDto update(Long id, DemandeCongeCreateUpdateRequest request);

    void delete(Long id);

    // ── Workflow transitions ──

    DemandeCongeDto approve(Long id);

    DemandeCongeDto reject(Long id);

    DemandeCongeDto cancel(Long id);
}
