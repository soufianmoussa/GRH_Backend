package com.example.sirh.modules.finance.service;

import com.example.sirh.modules.finance.criteria.CaisseRetraiteCriteria;
import com.example.sirh.modules.finance.dto.CaisseRetraiteDto;

import java.util.List;

public interface CaisseRetraiteService {

    List<CaisseRetraiteDto> findAll(CaisseRetraiteCriteria criteria);

    CaisseRetraiteDto findById(Long id);

    CaisseRetraiteDto save(CaisseRetraiteDto dto);

    CaisseRetraiteDto update(Long id, CaisseRetraiteDto dto);

    void delete(Long id);


}
