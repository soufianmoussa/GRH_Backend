package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.UniteStructurelleCriteria;
import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UniteStructurelleService {

    Page<UniteStructurelleDto> findAll(UniteStructurelleCriteria criteria, Pageable pageable);

    UniteStructurelleDto findById(Long id);

    UniteStructurelleDto create(UniteStructurelleCreateUpdateRequest request);

    UniteStructurelleDto update(Long id, UniteStructurelleCreateUpdateRequest request);

    void delete(Long id);
}