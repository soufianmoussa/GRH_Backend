package com.example.sirh.service.caisseRetraite;

import com.example.sirh.criteria.caisseRetraite.CaisseRetraiteCriteria;
import com.example.sirh.dto.caisseRetraite.CaisseRetraiteDto;

import java.util.List;

public interface CaisseRetraiteService {

    List<CaisseRetraiteDto> findAll(CaisseRetraiteCriteria criteria);

    CaisseRetraiteDto findById(Long id);

    CaisseRetraiteDto save(CaisseRetraiteDto dto);

    CaisseRetraiteDto update(Long id, CaisseRetraiteDto dto);

    void delete(Long id);


}
