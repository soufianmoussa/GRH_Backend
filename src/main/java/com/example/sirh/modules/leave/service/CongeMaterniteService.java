package com.example.sirh.modules.leave.service;


import com.example.sirh.modules.leave.criteria.CongeMaterniteCriteria;
import com.example.sirh.modules.leave.dto.CongeMaterniteCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.CongeMaterniteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CongeMaterniteService {

    Page<CongeMaterniteDto> findAll(CongeMaterniteCriteria criteria, Pageable pageable);

    CongeMaterniteDto findById(Long id);

    CongeMaterniteDto create(CongeMaterniteCreateUpdateRequest request);

    CongeMaterniteDto update(Long id, CongeMaterniteCreateUpdateRequest request);

    void delete(Long id);
}
