package com.example.sirh.service.Echelon.impl;

import com.example.sirh.criteria.Echelon.AgentEchelonCriteria;
import com.example.sirh.dto.Echelon.AgentEchelonCreateUpdateRequest;
import com.example.sirh.dto.Echelon.AgentEchelonDto;
import com.example.sirh.entity.Echelon.AgentEchelonEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.Echelon.AgentEchelonMapper;
import com.example.sirh.repository.Echelon.AgentEchelonRepository;
import com.example.sirh.repository.Echelon.EchelonRepository;
import com.example.sirh.service.Echelon.AgentEchelonService;
import com.example.sirh.specification.Echelon.AgentEchelonSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AgentEchelonServiceImpl implements AgentEchelonService {

    private final AgentEchelonRepository agentEchelonRepository;
    private final EchelonRepository echelonRepository;
    private final AgentEchelonMapper agentEchelonMapper;

    @Override
    public Page<AgentEchelonDto> findAll(AgentEchelonCriteria criteria, Pageable pageable) {
        return agentEchelonRepository.findAll(AgentEchelonSpecification.build(criteria), pageable)
                .map(agentEchelonMapper::toDto);
    }

    @Override
    public AgentEchelonDto findById(Long id) {
        AgentEchelonEntity entity = agentEchelonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AgentEchelon not found with id=" + id));
        return agentEchelonMapper.toDto(entity);
    }

    @Override
    public AgentEchelonDto create(AgentEchelonCreateUpdateRequest request) {
        AgentEchelonEntity entity = agentEchelonMapper.toEntity(request);
        entity.setEchelon(echelonRepository.findById(request.getEchelonId())
                .orElseThrow(() -> new ResourceNotFoundException("Echelon not found with id=" + request.getEchelonId())));
        return agentEchelonMapper.toDto(agentEchelonRepository.save(entity));
    }

    @Override
    public AgentEchelonDto update(Long id, AgentEchelonCreateUpdateRequest request) {
        AgentEchelonEntity entity = agentEchelonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AgentEchelon not found with id=" + id));

        agentEchelonMapper.updateEntityFromRequest(request, entity);
        entity.setEchelon(echelonRepository.findById(request.getEchelonId())
                .orElseThrow(() -> new ResourceNotFoundException("Echelon not found with id=" + request.getEchelonId())));

        return agentEchelonMapper.toDto(agentEchelonRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!agentEchelonRepository.existsById(id)) {
            throw new ResourceNotFoundException("AgentEchelon not found with id=" + id);
        }
        agentEchelonRepository.deleteById(id);
    }
}
