package com.example.sirh.modules.organization.service.impl;

import com.example.sirh.modules.organization.criteria.PosteTravailCriteria;
import com.example.sirh.modules.organization.dto.PosteTravailDTO;
import com.example.sirh.modules.reference.entity.EmploiEntity;
import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import com.example.sirh.modules.organization.entity.PosteTravail;
import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.organization.mapper.PosteTravailMapper;
import com.example.sirh.modules.reference.repository.EmploiRepository;
import com.example.sirh.modules.reference.repository.FamilleEmploiRepository;
import com.example.sirh.modules.organization.repository.ActiviteRepository;
import com.example.sirh.modules.organization.repository.PosteTravailRepository;
import com.example.sirh.modules.reference.repository.FamilleProfessionnelleRepository;
import com.example.sirh.modules.organization.service.PosteTravailService;
import com.example.sirh.modules.organization.specification.PosteTravailSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PosteTravailServiceImpl implements PosteTravailService {

    private final PosteTravailRepository posteTravailRepository;
    private final ActiviteRepository activiteRepository;
    private final FamilleProfessionnelleRepository familleProfessionnelleRepository;
    private final FamilleEmploiRepository familleEmploiRepository;
    private final EmploiRepository emploiRepository;
    private final PosteTravailMapper posteTravailMapper;

    /* ================= CREATE ================= */

    @Override
    public PosteTravailDTO create(PosteTravailDTO dto) {
        PosteTravail entity = posteTravailMapper.toEntity(dto);
        resolveClassifications(entity, dto);
        PosteTravail saved = posteTravailRepository.save(entity);
        return posteTravailMapper.toDto(saved);
    }

    /* ================= UPDATE ================= */

    @Override
    public PosteTravailDTO update(Long id, PosteTravailDTO dto) {
        PosteTravail existing = posteTravailRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Poste de travail introuvable, id=" + id));

        existing.setDesignationObjet(dto.getDesignationObjet());
        existing.setDescription(dto.getDescription());
        resolveClassifications(existing, dto);

        return posteTravailMapper.toDto(posteTravailRepository.save(existing));
    }

    /* ================= SEARCH ================= */

    @Override
    @Transactional(readOnly = true)
    public List<PosteTravailDTO> search(PosteTravailCriteria criteria) {
        return posteTravailRepository
                .findAll(PosteTravailSpecification.withCriteria(criteria))
                .stream()
                .map(posteTravailMapper::toDto)
                .toList();
    }

    /* ================= FIND ================= */

    @Override
    @Transactional(readOnly = true)
    public List<PosteTravailDTO> findAll() {
        return posteTravailRepository.findAll()
                .stream()
                .map(posteTravailMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PosteTravailDTO findById(Long id) {
        return posteTravailRepository.findById(id)
                .map(posteTravailMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Poste de travail introuvable, id=" + id));
    }

    /* ================= DELETE ================= */

    @Override
    public void delete(Long id) {
        if (!posteTravailRepository.existsById(id)) {
            throw new ResourceNotFoundException("Poste de travail introuvable, id=" + id);
        }
        if (activiteRepository.existsByPosteTravailId(id)) {
            throw new BadRequestException(
                    "Impossible de supprimer ce poste de travail : des activités y sont encore rattachées. "
                            + "Veuillez d'abord supprimer ou réaffecter les activités.");
        }
        posteTravailRepository.deleteById(id);
    }

    /* ================= PRIVATE HELPERS ================= */

    private void resolveClassifications(PosteTravail entity, PosteTravailDTO dto) {
        // Famille professionnelle
        if (dto.getFamilleProfessionnelleId() != null) {
            FamilleProfessionnelleEntity fp = familleProfessionnelleRepository
                    .findById(dto.getFamilleProfessionnelleId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Famille professionnelle introuvable, id=" + dto.getFamilleProfessionnelleId()));
            entity.setFamilleProfessionnelleEntity(fp);
        } else {
            entity.setFamilleProfessionnelleEntity(null);
        }

        // Famille d'emploi
        if (dto.getFamilleEmploiId() != null) {
            FamilleEmploiEntity fe = familleEmploiRepository
                    .findById(dto.getFamilleEmploiId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Famille d'emploi introuvable, id=" + dto.getFamilleEmploiId()));
            entity.setFamilleEmploiEntity(fe);
        } else {
            entity.setFamilleEmploiEntity(null);
        }

        // Emploi
        if (dto.getEmploiId() != null) {
            EmploiEntity emp = emploiRepository
                    .findById(dto.getEmploiId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Emploi introuvable, id=" + dto.getEmploiId()));

            // Consistency check: emploi must belong to the selected famille d'emploi
            if (dto.getFamilleEmploiId() != null
                    && !emp.getFamilleEmploi().getId().equals(dto.getFamilleEmploiId())) {
                throw new BadRequestException(
                        "L'emploi sélectionné (id=" + dto.getEmploiId()
                                + ") n'appartient pas à la famille d'emploi sélectionnée (id="
                                + dto.getFamilleEmploiId() + ")");
            }
            entity.setEmploiEntity(emp);
        } else {
            entity.setEmploiEntity(null);
        }
    }
}
