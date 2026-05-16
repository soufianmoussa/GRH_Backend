package com.example.sirh.service.demandesConges;

import com.example.sirh.criteria.demandesConges.DemandeCongeCriteria;
import com.example.sirh.dto.demandesConges.DemandeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.DemandeCongeDto;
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
