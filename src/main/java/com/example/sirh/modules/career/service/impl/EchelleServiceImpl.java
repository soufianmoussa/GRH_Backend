package com.example.sirh.modules.career.service.impl;


import com.example.sirh.modules.career.criteria.EchelleCriteria;
import com.example.sirh.modules.career.dto.EchelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelleDto;
import com.example.sirh.modules.career.entity.EchelleEntity;
import com.example.sirh.modules.career.mapper.EchelleMapper;
import com.example.sirh.modules.career.repository.EchelleRepository;
import com.example.sirh.modules.career.service.EchelleService;
import com.example.sirh.modules.career.specification.EchelleSpecification;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EchelleServiceImpl implements EchelleService {

    private final EchelleRepository echelleRepository;
    private final EchelleMapper echelleMapper;

    @Override
    public Page<EchelleDto> findAll(EchelleCriteria criteria, Pageable pageable) {
        return echelleRepository.findAll(EchelleSpecification.build(criteria), pageable)
                .map(echelleMapper::toDto);
    }

    @Override
    public EchelleDto findById(Long id) {
        EchelleEntity entity = echelleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Echelle not found with id=" + id));
        return echelleMapper.toDto(entity);
    }

    @Override
    public EchelleDto create(EchelleCreateUpdateRequest request) {
        EchelleEntity entity = echelleMapper.toEntity(request);
        entity.setNiveauDiplome(normalize(request.getNiveauDiplome()));
        return echelleMapper.toDto(echelleRepository.save(entity));
    }

    @Override
    public EchelleDto update(Long id, EchelleCreateUpdateRequest request) {
        EchelleEntity entity = echelleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Echelle not found with id=" + id));

        echelleMapper.updateEntityFromRequest(request, entity);
        entity.setNiveauDiplome(normalize(request.getNiveauDiplome()));
        return echelleMapper.toDto(echelleRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!echelleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Echelle not found with id=" + id);
        }
        echelleRepository.deleteById(id);
    }

    private String normalize(String v) {
        if (v == null) return null;
        String t = v.trim();
        return t.isEmpty() ? null : t;
    }
}
