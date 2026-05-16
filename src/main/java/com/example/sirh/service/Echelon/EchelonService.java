package com.example.sirh.service.Echelon;

import com.example.sirh.criteria.Echelon.EchelonCriteria;
import com.example.sirh.dto.Echelon.EchelonCreateUpdateRequest;
import com.example.sirh.dto.Echelon.EchelonDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EchelonService {

    Page<EchelonDto> findAll(EchelonCriteria criteria, Pageable pageable);

    EchelonDto findById(Long id);

    EchelonDto create(EchelonCreateUpdateRequest request);

    EchelonDto update(Long id, EchelonCreateUpdateRequest request);

    void delete(Long id);
}
