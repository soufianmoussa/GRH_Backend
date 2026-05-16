package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.criteria.AgentEchelonCriteria;
import com.example.sirh.modules.career.dto.AgentEchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AgentEchelonDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AgentEchelonService {

    Page<AgentEchelonDto> findAll(AgentEchelonCriteria criteria, Pageable pageable);

    AgentEchelonDto findById(Long id);

    AgentEchelonDto create(AgentEchelonCreateUpdateRequest request);

    AgentEchelonDto update(Long id, AgentEchelonCreateUpdateRequest request);

    void delete(Long id);
}
