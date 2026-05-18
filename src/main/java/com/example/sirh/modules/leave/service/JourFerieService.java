package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.dto.JourFerieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.JourFerieDto;

import java.util.List;

public interface JourFerieService {

    List<JourFerieDto> findAll();

    List<JourFerieDto> findByYear(int year);

    JourFerieDto findById(Long id);

    JourFerieDto create(JourFerieCreateUpdateRequest request);

    JourFerieDto update(Long id, JourFerieCreateUpdateRequest request);

    void delete(Long id);
}
