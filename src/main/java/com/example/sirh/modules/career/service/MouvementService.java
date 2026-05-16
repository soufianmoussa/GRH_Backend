package com.example.sirh.modules.career.service;


import com.example.sirh.modules.career.criteria.MouvementCriteria;
import com.example.sirh.modules.career.dto.MouvementDto;

import java.util.List;

public interface MouvementService {

    List<MouvementDto> search(MouvementCriteria criteria);

    List<MouvementDto> searchMyMouvements(MouvementCriteria criteria);

    MouvementDto getById(Long id);

    MouvementDto save(MouvementDto dto);

    MouvementDto update(Long id, MouvementDto dto);

    void delete(Long id);
}
