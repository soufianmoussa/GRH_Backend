package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.criteria.ResponsableUniteCriteria;
import com.example.sirh.modules.organization.dto.ResponsableUniteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.ResponsableUniteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ResponsableUniteService {

    Page<ResponsableUniteDto> findAll(ResponsableUniteCriteria criteria, Pageable pageable);

    ResponsableUniteDto findById(Long id);

    ResponsableUniteDto create(ResponsableUniteCreateUpdateRequest request);

    ResponsableUniteDto update(Long id, ResponsableUniteCreateUpdateRequest request);

    void delete(Long id);
}