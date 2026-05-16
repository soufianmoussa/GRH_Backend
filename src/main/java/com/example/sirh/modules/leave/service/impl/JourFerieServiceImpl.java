package com.example.sirh.modules.leave.service.impl;

import com.example.sirh.modules.leave.dto.JourFerieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.JourFerieDto;
import com.example.sirh.modules.leave.entity.JourFerie;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.leave.mapper.JourFerieMapper;
import com.example.sirh.modules.leave.repository.JourFerieRepository;
import com.example.sirh.modules.leave.service.JourFerieService;
import com.example.sirh.modules.leave.service.PublicHolidayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JourFerieServiceImpl implements JourFerieService {

    private final JourFerieRepository repository;
    private final JourFerieMapper mapper;
    private final PublicHolidayService publicHolidayService;

    @Override
    @Transactional(readOnly = true)
    public List<JourFerieDto> findAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JourFerieDto> findByYear(int year) {
        return repository.findByYear(year).stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JourFerieDto findById(Long id) {
        return mapper.toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jour férié introuvable, id=" + id)));
    }

    @Override
    @Transactional
    public JourFerieDto create(JourFerieCreateUpdateRequest request) {
        if (repository.existsByDate(request.getDate())) {
            throw new ConflictException("Un jour férié existe déjà pour la date " + request.getDate());
        }
        JourFerie entity = mapper.toEntity(request);
        if (entity.getCountryCode() == null) entity.setCountryCode("MA");
        if (entity.getRecurring() == null) entity.setRecurring(false);
        JourFerieDto saved = mapper.toDto(repository.save(entity));
        publicHolidayService.clearCache(request.getDate().getYear());
        return saved;
    }

    @Override
    @Transactional
    public JourFerieDto update(Long id, JourFerieCreateUpdateRequest request) {
        JourFerie entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jour férié introuvable, id=" + id));
        int oldYear = entity.getDate().getYear();
        mapper.updateEntityFromRequest(request, entity);
        JourFerieDto saved = mapper.toDto(repository.save(entity));
        publicHolidayService.clearCache(oldYear);
        if (request.getDate() != null && request.getDate().getYear() != oldYear) {
            publicHolidayService.clearCache(request.getDate().getYear());
        }
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        JourFerie entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jour férié introuvable, id=" + id));
        int year = entity.getDate().getYear();
        repository.delete(entity);
        publicHolidayService.clearCache(year);
    }
}
