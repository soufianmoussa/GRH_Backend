package com.example.sirh.modules.communications.service;

import com.example.sirh.modules.communications.criteria.CommunicationCriteria;
import com.example.sirh.modules.communications.dto.CommunicationCreateUpdateRequest;
import com.example.sirh.modules.communications.dto.CommunicationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommunicationService {

    Page<CommunicationDto> findAll(CommunicationCriteria criteria, Pageable pageable);

    CommunicationDto findById(Long id);

    CommunicationDto create(CommunicationCreateUpdateRequest request);

    CommunicationDto update(Long id, CommunicationCreateUpdateRequest request);

    void delete(Long id);
}
