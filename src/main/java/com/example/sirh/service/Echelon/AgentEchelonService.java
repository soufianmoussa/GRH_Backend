package com.example.sirh.service.Echelon;

import com.example.sirh.criteria.Echelon.AgentEchelonCriteria;
import com.example.sirh.dto.Echelon.AgentEchelonCreateUpdateRequest;
import com.example.sirh.dto.Echelon.AgentEchelonDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AgentEchelonService {

    Page<AgentEchelonDto> findAll(AgentEchelonCriteria criteria, Pageable pageable);

    AgentEchelonDto findById(Long id);

    AgentEchelonDto create(AgentEchelonCreateUpdateRequest request);

    AgentEchelonDto update(Long id, AgentEchelonCreateUpdateRequest request);

    void delete(Long id);
}
