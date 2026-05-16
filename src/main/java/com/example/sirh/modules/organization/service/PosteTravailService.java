package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.criteria.PosteTravailCriteria;
import com.example.sirh.modules.organization.dto.PosteTravailDTO;

import java.util.List;

public interface PosteTravailService {

    PosteTravailDTO create(PosteTravailDTO dto);

    PosteTravailDTO update(Long id, PosteTravailDTO dto);

    List<PosteTravailDTO> search(PosteTravailCriteria criteria);

    List<PosteTravailDTO> findAll();

    PosteTravailDTO findById(Long id);

    void delete(Long id);
}
