package com.example.sirh.service.ServiceAnterieur;

import com.example.sirh.criteria.ServiceAnterieur.ServiceAnterieurCriteria;
import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurCreateUpdateRequest;
import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ServiceAnterieurService {

    Page<ServiceAnterieurDto> findAll(ServiceAnterieurCriteria criteria, Pageable pageable);

    ServiceAnterieurDto findById(Long id);

    ServiceAnterieurDto create(ServiceAnterieurCreateUpdateRequest request);

    ServiceAnterieurDto update(Long id, ServiceAnterieurCreateUpdateRequest request);

    void delete(Long id);
}
