package com.example.sirh.service.referentielDesCompetences;


import com.example.sirh.criteria.referentielDesCompetences.CompetenceCriteria;
import com.example.sirh.dto.referentielDesCompetences.CompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.CompetenceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CompetenceService {

    Page<CompetenceDto> findAll(CompetenceCriteria criteria, Pageable pageable);

    CompetenceDto findById(Long id);

    CompetenceDto create(CompetenceCreateUpdateRequest request);

    CompetenceDto update(Long id, CompetenceCreateUpdateRequest request);

    void delete(Long id);
}
