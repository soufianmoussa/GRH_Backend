package com.example.sirh.service.avancement;


import com.example.sirh.criteria.avancement.AvancementCriteria;
import com.example.sirh.dto.avancement.AvancementCreateUpdateRequest;
import com.example.sirh.dto.avancement.AvancementDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AvancementService {

    Page<AvancementDto> findAll(AvancementCriteria criteria, Pageable pageable);

    Page<AvancementDto> findMine(Pageable pageable);

    AvancementDto findById(Long id);

    AvancementDto create(AvancementCreateUpdateRequest request);

    AvancementDto update(Long id, AvancementCreateUpdateRequest request);

    void delete(Long id);
}
