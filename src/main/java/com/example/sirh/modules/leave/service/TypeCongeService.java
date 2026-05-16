package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.dto.TypeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.TypeCongeDto;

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
