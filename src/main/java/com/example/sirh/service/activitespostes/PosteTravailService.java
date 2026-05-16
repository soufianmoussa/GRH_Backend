package com.example.sirh.service.activitespostes;

import com.example.sirh.criteria.activitespostes.PosteTravailCriteria;
import com.example.sirh.dto.activitespostes.PosteTravailDTO;

import java.util.List;

public interface PosteTravailService {

    PosteTravailDTO create(PosteTravailDTO dto);

    PosteTravailDTO update(Long id, PosteTravailDTO dto);

    List<PosteTravailDTO> search(PosteTravailCriteria criteria);

    List<PosteTravailDTO> findAll();

    PosteTravailDTO findById(Long id);

    void delete(Long id);
}
