package com.example.sirh.service.communications;

import com.example.sirh.criteria.communications.CommunicationCriteria;
import com.example.sirh.dto.communications.CommunicationCreateUpdateRequest;
import com.example.sirh.dto.communications.CommunicationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommunicationService {

    Page<CommunicationDto> findAll(CommunicationCriteria criteria, Pageable pageable);

    CommunicationDto findById(Long id);

    CommunicationDto create(CommunicationCreateUpdateRequest request);

    CommunicationDto update(Long id, CommunicationCreateUpdateRequest request);

    void delete(Long id);
}
