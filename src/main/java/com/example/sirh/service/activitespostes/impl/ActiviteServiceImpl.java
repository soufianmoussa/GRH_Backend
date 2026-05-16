package com.example.sirh.service.activitespostes.impl;

import com.example.sirh.criteria.activitespostes.ActiviteCriteria;
import com.example.sirh.dto.activitespostes.ActiviteCreateUpdateRequest;
import com.example.sirh.dto.activitespostes.ActiviteDTO;
import com.example.sirh.entity.activitespostes.Activite;
import com.example.sirh.entity.activitespostes.PosteTravail;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.activitespostes.ActiviteMapper;
import com.example.sirh.repository.activitespostes.ActiviteRepository;
import com.example.sirh.repository.activitespostes.PosteTravailRepository;
import com.example.sirh.service.activitespostes.ActiviteService;
import com.example.sirh.specification.activitespostes.ActiviteSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ActiviteServiceImpl implements ActiviteService {

    private final ActiviteRepository activiteRepository;
    private final PosteTravailRepository posteTravailRepository;
    private final ActiviteMapper activiteMapper;

    /* ================= CREATE ================= */

    @Override
    public ActiviteDTO create(ActiviteCreateUpdateRequest request) {
        PosteTravail pt = resolvePosteTravail(request.getPosteTravailId());
        validateUniqueness(request.getDesignationObjet(), request.getPosteTravailId(), null);

        Activite entity = activiteMapper.toEntity(request);
        entity.setPosteTravail(pt);
        return activiteMapper.toDto(activiteRepository.save(entity));
    }

    /* ================= UPDATE ================= */

    @Override
    public ActiviteDTO update(Long id, ActiviteCreateUpdateRequest request) {
        Activite existing = activiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Activité introuvable, id=" + id));

        PosteTravail pt = resolvePosteTravail(request.getPosteTravailId());
        validateUniqueness(request.getDesignationObjet(), request.getPosteTravailId(), id);

        activiteMapper.updateEntity(request, existing);
        existing.setPosteTravail(pt);
        return activiteMapper.toDto(activiteRepository.save(existing));
    }

    /* ================= FIND ================= */

    @Override
    @Transactional(readOnly = true)
    public ActiviteDTO findById(Long id) {
        return activiteRepository.findById(id)
                .map(activiteMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Activité introuvable, id=" + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActiviteDTO> findAll() {
        return activiteRepository.findAll().stream()
                .map(activiteMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActiviteDTO> findByPosteTravailId(Long posteTravailId) {
        if (!posteTravailRepository.existsById(posteTravailId)) {
            throw new ResourceNotFoundException(
                    "Poste de travail introuvable, id=" + posteTravailId);
        }
        return activiteRepository.findByPosteTravailId(posteTravailId).stream()
                .map(activiteMapper::toDto)
                .toList();
    }

    /* ================= SEARCH ================= */

    @Override
    @Transactional(readOnly = true)
    public List<ActiviteDTO> search(ActiviteCriteria criteria) {
        return activiteRepository.findAll(ActiviteSpecification.withCriteria(criteria))
                .stream()
                .map(activiteMapper::toDto)
                .toList();
    }

    /* ================= DELETE ================= */

    @Override
    public void delete(Long id) {
        if (!activiteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Activité introuvable, id=" + id);
        }
        activiteRepository.deleteById(id);
    }

    /* ================= PRIVATE HELPERS ================= */

    private PosteTravail resolvePosteTravail(Long posteTravailId) {
        return posteTravailRepository.findById(posteTravailId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Poste de travail introuvable, id=" + posteTravailId));
    }

    private void validateUniqueness(String designation, Long posteTravailId, Long excludeId) {
        boolean duplicate;
        if (excludeId != null) {
            duplicate = activiteRepository
                    .existsByDesignationObjetIgnoreCaseAndPosteTravailIdAndIdNot(
                            designation, posteTravailId, excludeId);
        } else {
            duplicate = activiteRepository
                    .existsByDesignationObjetIgnoreCaseAndPosteTravailId(
                            designation, posteTravailId);
        }
        if (duplicate) {
            throw new BadRequestException(
                    "Une activité avec cette désignation existe déjà pour ce poste de travail");
        }
    }
}
