package com.example.sirh.service.demandesConges;

import com.example.sirh.dto.demandesConges.TypeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.TypeCongeDto;

import java.util.List;

public interface TypeCongeService {

    List<TypeCongeDto> findAll();

    List<TypeCongeDto> findActive();

    TypeCongeDto findById(Long id);

    TypeCongeDto findByCode(String code);

    TypeCongeDto create(TypeCongeCreateUpdateRequest request);

    TypeCongeDto update(Long id, TypeCongeCreateUpdateRequest request);

    void delete(Long id);
}
