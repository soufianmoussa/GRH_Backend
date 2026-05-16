package com.example.sirh.service.echelle;

import com.example.sirh.criteria.echelle.EchelleCriteria;
import com.example.sirh.dto.echelle.EchelleCreateUpdateRequest;
import com.example.sirh.dto.echelle.EchelleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EchelleService {

    Page<EchelleDto> findAll(EchelleCriteria criteria, Pageable pageable);

    EchelleDto findById(Long id);

    EchelleDto create(EchelleCreateUpdateRequest request);

    EchelleDto update(Long id, EchelleCreateUpdateRequest request);

    void delete(Long id);

}
