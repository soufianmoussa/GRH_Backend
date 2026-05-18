package com.example.sirh.modules.reference.service;

import com.example.sirh.modules.reference.criteria.DistinctionHonorifiqueCriteria;
import com.example.sirh.modules.reference.dto.DistinctionHonorifiqueDto;

import java.util.List;

public interface DistinctionHonorifiqueService {

    List<DistinctionHonorifiqueDto> findAll(DistinctionHonorifiqueCriteria criteria);

    DistinctionHonorifiqueDto findById(Long id);

    DistinctionHonorifiqueDto save(DistinctionHonorifiqueDto dto);

    DistinctionHonorifiqueDto update(Long id, DistinctionHonorifiqueDto dto);

    void delete(Long id);

}
