package com.example.sirh.service.gestionDesMaternite;


import com.example.sirh.criteria.gestionDesMaternite.CongeMaterniteCriteria;
import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CongeMaterniteService {

    Page<CongeMaterniteDto> findAll(CongeMaterniteCriteria criteria, Pageable pageable);

    CongeMaterniteDto findById(Long id);

    CongeMaterniteDto create(CongeMaterniteCreateUpdateRequest request);

    CongeMaterniteDto update(Long id, CongeMaterniteCreateUpdateRequest request);

    void delete(Long id);
}
