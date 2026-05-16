package com.example.sirh.service.activitespostes;

import com.example.sirh.criteria.activitespostes.ActiviteCriteria;
import com.example.sirh.dto.activitespostes.ActiviteCreateUpdateRequest;
import com.example.sirh.dto.activitespostes.ActiviteDTO;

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
