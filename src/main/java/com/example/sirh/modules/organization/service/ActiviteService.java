package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.criteria.ActiviteCriteria;
import com.example.sirh.modules.organization.dto.ActiviteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.ActiviteDTO;

import java.util.List;

public interface ActiviteService {

    ActiviteDTO create(ActiviteCreateUpdateRequest request);

    ActiviteDTO update(Long id, ActiviteCreateUpdateRequest request);

    ActiviteDTO findById(Long id);

    List<ActiviteDTO> findAll();

    List<ActiviteDTO> findByPosteTravailId(Long posteTravailId);

    List<ActiviteDTO> search(ActiviteCriteria criteria);

    void delete(Long id);
}
