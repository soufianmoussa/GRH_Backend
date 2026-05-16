package com.example.sirh.service.distinctionsHonorifiques;

import com.example.sirh.criteria.distinctionsHonorifiques.DistinctionHonorifiqueCriteria;
import com.example.sirh.dto.distinctionsHonorifiques.DistinctionHonorifiqueDto;

import java.util.List;

public interface DistinctionHonorifiqueService {

    List<DistinctionHonorifiqueDto> findAll(DistinctionHonorifiqueCriteria criteria);

    DistinctionHonorifiqueDto findById(Long id);

    DistinctionHonorifiqueDto save(DistinctionHonorifiqueDto dto);

    DistinctionHonorifiqueDto update(Long id, DistinctionHonorifiqueDto dto);

    void delete(Long id);

}
