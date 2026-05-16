package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.agent.criteria.MatriculeCriteria;
import com.example.sirh.modules.agent.dto.MatriculeCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.MatriculeDto;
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
