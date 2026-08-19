package com.example.sirh.modules.leave.service.impl;

import com.example.sirh.modules.leave.dto.TypeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.TypeCongeDto;
import com.example.sirh.modules.leave.entity.TypeCongeEntity;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.leave.mapper.TypeCongeMapper;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.leave.repository.SoldeCongeRepository;
import com.example.sirh.modules.leave.repository.TypeCongeRepository;
import com.example.sirh.modules.leave.service.TypeCongeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class TypeCongeServiceImpl implements TypeCongeService {

    private final TypeCongeRepository repository;
    private final TypeCongeMapper mapper;
    private final DemandeCongeRepository demandeCongeRepository;
    private final SoldeCongeRepository soldeCongeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TypeCongeDto> findAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypeCongeDto> findActive() {
        return repository.findByActiveTrue().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TypeCongeDto findById(Long id) {
        return mapper.toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Type de congé introuvable, id=" + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public TypeCongeDto findByCode(String code) {
        return mapper.toDto(repository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Type de congé introuvable, code=" + code)));
    }

    @Override
    @Transactional
    public TypeCongeDto create(TypeCongeCreateUpdateRequest request) {
        String code = normalizeCode(request.getCode());
        if (repository.existsByCode(code)) {
            throw new ConflictException("Un type de congé avec le code '" + code + "' existe déjà.");
        }
        TypeCongeEntity entity = mapper.toEntity(request);
        entity.setCode(code);
        applyDefaults(entity);
        return mapper.toDto(repository.save(entity));
    }

    /**
     * Les types de congé sont librement administrables : le code n'est plus contraint à une
     * énumération figée. Il reste cependant un <b>identifiant technique</b> stocké tel quel dans
     * {@code demandes_conge.type} et {@code soldes_conge.type_conge} — on impose donc une forme
     * stable (majuscules, chiffres, tirets bas) plutôt qu'un libellé libre qui rendrait les
     * données pénibles à exploiter. Le nom affiché se saisit dans {@code label}.
     */
    private static final Pattern CODE_FORMAT = Pattern.compile("[A-Z][A-Z0-9_]{1,29}");

    private String normalizeCode(String code) {
        String normalized = code == null ? "" : code.trim().toUpperCase().replace(' ', '_');
        if (!CODE_FORMAT.matcher(normalized).matches()) {
            throw new BadRequestException(
                    "Le code '" + code + "' est invalide. Utilisez 2 à 30 caractères : lettres non "
                            + "accentuées, chiffres et tirets bas, en commençant par une lettre "
                            + "(ex. CONGE_FORMATION). Le nom affiché se saisit dans le libellé.");
        }
        return normalized;
    }

    @Override
    @Transactional
    public TypeCongeDto update(Long id, TypeCongeCreateUpdateRequest request) {
        TypeCongeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Type de congé introuvable, id=" + id));

        String code = normalizeCode(request.getCode());

        // Renommer un code déjà utilisé orphelinerait les demandes et soldes qui le portent :
        // ils référencent le code, pas l'identifiant technique de la ligne.
        if (!entity.getCode().equals(code)) {
            if (repository.existsByCode(code)) {
                throw new ConflictException("Un type de congé avec le code '" + code + "' existe déjà.");
            }
            requireNotInUse(entity.getCode(),
                    "Le code de ce type de congé ne peut plus être modifié : des demandes ou des "
                            + "soldes y font référence. Créez plutôt un nouveau type.");
        }

        mapper.updateEntityFromRequest(request, entity);
        entity.setCode(code);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TypeCongeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Type de congé introuvable, id=" + id));

        requireNotInUse(entity.getCode(),
                "Ce type de congé est utilisé par des demandes ou des soldes existants et ne peut "
                        + "pas être supprimé. Désactivez-le pour qu'il ne soit plus proposé aux agents.");

        repository.deleteById(id);
    }

    /**
     * Refuse de rendre orphelines des données historiques. La désactivation ({@code active=false})
     * reste toujours possible : le type disparaît du formulaire de demande sans que l'historique
     * des congés déjà pris ne devienne illisible.
     */
    private void requireNotInUse(String code, String message) {
        if (demandeCongeRepository.existsByType(code) || soldeCongeRepository.existsByTypeConge(code)) {
            throw new ConflictException(message);
        }
    }

    private void applyDefaults(TypeCongeEntity entity) {
        if (entity.getDeductible() == null) entity.setDeductible(false);
        if (entity.getRequiresAttachment() == null) entity.setRequiresAttachment(false);
        if (entity.getRequiresMedicalCertificate() == null) entity.setRequiresMedicalCertificate(false);
        if (entity.getActive() == null) entity.setActive(true);
        if (entity.getCountsWorkingDaysOnly() == null) entity.setCountsWorkingDaysOnly(true);
        if (entity.getRequiresApproval() == null) entity.setRequiresApproval(true);
        if (entity.getDefaultBaseDays() == null) entity.setDefaultBaseDays(0);
    }
}
