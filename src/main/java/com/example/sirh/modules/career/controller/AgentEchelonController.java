package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.criteria.AgentEchelonCriteria;
import com.example.sirh.modules.career.dto.AgentEchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AgentEchelonDto;
import com.example.sirh.modules.career.service.AgentEchelonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent-echelons")
@RequiredArgsConstructor
public class AgentEchelonController {

    private final AgentEchelonService agentEchelonService;

    @GetMapping
    public Page<AgentEchelonDto> getAll(AgentEchelonCriteria criteria, Pageable pageable) {
        return agentEchelonService.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public AgentEchelonDto getById(@PathVariable Long id) {
        return agentEchelonService.findById(id);
    }

    @PostMapping
    public AgentEchelonDto create(@Valid @RequestBody AgentEchelonCreateUpdateRequest request) {
        return agentEchelonService.create(request);
    }

    @PutMapping("/{id}")
    public AgentEchelonDto update(@PathVariable Long id,
                                  @Valid @RequestBody AgentEchelonCreateUpdateRequest request) {
        return agentEchelonService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        agentEchelonService.delete(id);
    }
}
