package com.example.sirh.service.holidays;

import com.example.sirh.dto.holidays.JourFerieCreateUpdateRequest;
import com.example.sirh.dto.holidays.JourFerieDto;

import java.util.List;

public interface JourFerieService {

    List<JourFerieDto> findAll();

    List<JourFerieDto> findByYear(int year);

    JourFerieDto findById(Long id);

    JourFerieDto create(JourFerieCreateUpdateRequest request);

    JourFerieDto update(Long id, JourFerieCreateUpdateRequest request);

    void delete(Long id);
}
