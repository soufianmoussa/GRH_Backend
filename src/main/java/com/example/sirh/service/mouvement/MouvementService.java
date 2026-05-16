package com.example.sirh.service.mouvement;


import com.example.sirh.criteria.mouvement.MouvementCriteria;
import com.example.sirh.dto.mouvement.MouvementDto;

import java.util.List;

public interface MouvementService {

    List<MouvementDto> search(MouvementCriteria criteria);

    List<MouvementDto> searchMyMouvements(MouvementCriteria criteria);

    MouvementDto getById(Long id);

    MouvementDto save(MouvementDto dto);

    MouvementDto update(Long id, MouvementDto dto);

    void delete(Long id);
}
