package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.agent.criteria.ServiceAnterieurCriteria;
import com.example.sirh.modules.agent.dto.ServiceAnterieurCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.ServiceAnterieurDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ServiceAnterieurService {

    Page<ServiceAnterieurDto> findAll(ServiceAnterieurCriteria criteria, Pageable pageable);

    ServiceAnterieurDto findById(Long id);

    ServiceAnterieurDto create(ServiceAnterieurCreateUpdateRequest request);

    ServiceAnterieurDto update(Long id, ServiceAnterieurCreateUpdateRequest request);

    void delete(Long id);
}
