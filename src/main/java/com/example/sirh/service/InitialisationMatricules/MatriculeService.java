package com.example.sirh.service.InitialisationMatricules;

import com.example.sirh.criteria.InitialisationMatricules.MatriculeCriteria;
import com.example.sirh.dto.InitialisationMatricules.MatriculeCreateUpdateRequest;
import com.example.sirh.dto.InitialisationMatricules.MatriculeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MatriculeService {

    Page<MatriculeDto> findAll(MatriculeCriteria criteria, Pageable pageable);

    List<MatriculeDto> findAvailable();

    MatriculeDto findById(Long id);

    MatriculeDto create(MatriculeCreateUpdateRequest request);

    MatriculeDto update(Long id, MatriculeCreateUpdateRequest request);

    void delete(Long id);
}
