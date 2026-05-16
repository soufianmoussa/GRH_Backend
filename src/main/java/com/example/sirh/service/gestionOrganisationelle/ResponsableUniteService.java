package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.ResponsableUniteCriteria;
import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ResponsableUniteService {

    Page<ResponsableUniteDto> findAll(ResponsableUniteCriteria criteria, Pageable pageable);

    ResponsableUniteDto findById(Long id);

    ResponsableUniteDto create(ResponsableUniteCreateUpdateRequest request);

    ResponsableUniteDto update(Long id, ResponsableUniteCreateUpdateRequest request);

    void delete(Long id);
}