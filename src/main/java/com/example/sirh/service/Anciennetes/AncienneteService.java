package com.example.sirh.service.Anciennetes;

import com.example.sirh.criteria.Anciennetes.AncienneteCriteria;
import com.example.sirh.dto.Anciennetes.AncienneteCreateUpdateRequest;
import com.example.sirh.dto.Anciennetes.AncienneteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AncienneteService {

    Page<AncienneteDto> findAll(AncienneteCriteria criteria, Pageable pageable);

    AncienneteDto findById(Long id);

    AncienneteDto create(AncienneteCreateUpdateRequest request);

    AncienneteDto update(Long id, AncienneteCreateUpdateRequest request);

    void delete(Long id);
}
