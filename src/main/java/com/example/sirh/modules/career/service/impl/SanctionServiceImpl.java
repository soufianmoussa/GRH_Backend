package com.example.sirh.modules.career.service.impl;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.career.criteria.SanctionCriteria;
import com.example.sirh.modules.career.dto.SanctionCreateUpdateRequest;
import com.example.sirh.modules.career.dto.SanctionDto;
import com.example.sirh.modules.career.entity.Sanction;
import com.example.sirh.modules.career.enums.ActStatus;
import com.example.sirh.modules.career.mapper.SanctionMapper;
import com.example.sirh.modules.career.repository.SanctionRepository;
import com.example.sirh.modules.career.service.SanctionService;
import com.example.sirh.modules.career.specification.SanctionSpecification;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ForbiddenScopeException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SanctionServiceImpl implements SanctionService {

    /**
     * Statuts « en cours » : tant qu'une sanction y est, l'agent ne peut pas en
     * avoir une seconde (anti-conflit, modèle ACTIVE_OVERLAP_STATUSES du congé).
     */
    private static final Set<ActStatus> IN_FLIGHT = EnumSet.of(
            ActStatus.BROUILLON, ActStatus.SOUMIS, ActStatus.EN_VALIDATION_RH,
            ActStatus.EN_VALIDATION_RESPONSABLE, ActStatus.VALIDE);

    private final SanctionRepository repository;
    private final SanctionMapper mapper;
    private final AgentRepository agentRepository;
    private final ISecurityScopeService securityScope;

    // ---------------------------------------------------------------- READ

    @Override
    @Transactional(readOnly = true)
    public List<SanctionDto> search(SanctionCriteria criteria) {
        if (!securityScope.isAdmin()) {
            criteria.setAgentIds(securityScope.allowedAgentIds());
        }
        return mapper.toDtoList(repository.findAll(SanctionSpecification.byCriteria(criteria)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SanctionDto> searchMine(SanctionCriteria criteria) {
        criteria.setAgentId(securityScope.currentAgentId());
        return mapper.toDtoList(repository.findAll(SanctionSpecification.byCriteria(criteria)));
    }

    @Override
    @Transactional(readOnly = true)
    public SanctionDto getById(Long id) {
        Sanction sanction = findOrThrow(id);
        securityScope.requireOwnershipByAgentId(sanction.getAgent().getId());
        return mapper.toDto(sanction);
    }

    // -------------------------------------------------------------- CREATE / UPDATE

    @Override
    public SanctionDto create(SanctionCreateUpdateRequest request) {
        requireAdmin("créer");
        validateDates(request);

        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agent introuvable avec l'id " + request.getAgentId()));

        if (repository.existsByAgentIdAndStatusIn(agent.getId(), IN_FLIGHT)) {
            throw new ConflictException(
                    "Une sanction est déjà en cours pour cet agent. Clôturez-la avant d'en créer une nouvelle.");
        }

        String now = currentUsername();
        Sanction sanction = Sanction.builder()
                .agent(agent)
                .status(ActStatus.BROUILLON)
                .numeroDecision(generateNumeroDecision())
                .sanctionType(request.getSanctionType())
                .degre(request.getSanctionType().getDegre())
                .dateEffet(request.getDateEffet())
                .dateFin(request.getDateFin())
                .dateFaute(request.getDateFaute())
                .reductionTraitement(request.getReductionTraitement())
                .dateAmnistie(request.getDateAmnistie())
                .motif(request.getMotif())
                .createdBy(now)
                .createdAt(LocalDateTime.now())
                .build();

        return mapper.toDto(repository.save(sanction));
    }

    @Override
    public SanctionDto update(Long id, SanctionCreateUpdateRequest request) {
        requireAdmin("modifier");
        validateDates(request);

        Sanction sanction = findOrThrow(id);
        if (sanction.getStatus() != ActStatus.BROUILLON) {
            throw new BadRequestException(
                    "Seule une sanction au statut BROUILLON peut être modifiée. Statut actuel : "
                            + sanction.getStatus().name());
        }

        if (!sanction.getAgent().getId().equals(request.getAgentId())) {
            Agent agent = agentRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Agent introuvable avec l'id " + request.getAgentId()));
            sanction.setAgent(agent);
        }

        sanction.setSanctionType(request.getSanctionType());
        sanction.setDegre(request.getSanctionType().getDegre());
        sanction.setDateEffet(request.getDateEffet());
        sanction.setDateFin(request.getDateFin());
        sanction.setDateFaute(request.getDateFaute());
        sanction.setReductionTraitement(request.getReductionTraitement());
        sanction.setDateAmnistie(request.getDateAmnistie());
        sanction.setMotif(request.getMotif());
        touch(sanction);

        return mapper.toDto(repository.save(sanction));
    }

    @Override
    public void delete(Long id) {
        requireAdmin("supprimer");
        Sanction sanction = findOrThrow(id);
        if (sanction.getStatus() != ActStatus.BROUILLON) {
            throw new BadRequestException(
                    "Seul un brouillon peut être supprimé. Utilisez « Annuler » pour les autres statuts.");
        }
        repository.delete(sanction);
    }

    // -------------------------------------------------------------- WORKFLOW

    @Override
    public SanctionDto submit(Long id) {
        requireAdmin("soumettre");
        Sanction sanction = findOrThrow(id);
        requireStatus(sanction, ActStatus.BROUILLON);
        sanction.setStatus(ActStatus.SOUMIS);
        touch(sanction);
        return mapper.toDto(repository.save(sanction));
    }

    @Override
    public SanctionDto validate(Long id) {
        requireAdmin("valider");
        Sanction sanction = findOrThrow(id);
        requireStatus(sanction, ActStatus.SOUMIS,
                ActStatus.EN_VALIDATION_RH, ActStatus.EN_VALIDATION_RESPONSABLE);
        sanction.setStatus(ActStatus.VALIDE);
        sanction.setDateDecision(LocalDate.now());
        sanction.setValidatedBy(currentUsername());
        sanction.setValidatedAt(LocalDateTime.now());
        touch(sanction);
        return mapper.toDto(repository.save(sanction));
    }

    @Override
    public SanctionDto reject(Long id, String reason) {
        requireAdmin("rejeter");
        if (reason == null || reason.isBlank()) {
            throw new BadRequestException("Le motif de rejet est obligatoire.");
        }
        Sanction sanction = findOrThrow(id);
        requireStatus(sanction, ActStatus.SOUMIS,
                ActStatus.EN_VALIDATION_RH, ActStatus.EN_VALIDATION_RESPONSABLE);
        sanction.setStatus(ActStatus.REJETE);
        sanction.setRejectionReason(reason);
        touch(sanction);
        return mapper.toDto(repository.save(sanction));
    }

    @Override
    public SanctionDto cancel(Long id) {
        requireAdmin("annuler");
        Sanction sanction = findOrThrow(id);
        if (sanction.getStatus().isTerminal()) {
            throw new BadRequestException(
                    "Impossible d'annuler une sanction au statut : " + sanction.getStatus().name());
        }
        sanction.setStatus(ActStatus.ANNULE);
        touch(sanction);
        return mapper.toDto(repository.save(sanction));
    }

    @Override
    public SanctionDto apply(Long id) {
        requireAdmin("appliquer");
        Sanction sanction = findOrThrow(id);
        requireStatus(sanction, ActStatus.VALIDE);
        sanction.setStatus(ActStatus.APPLIQUE);
        touch(sanction);

        // C'est ICI — et seulement ici — que l'effet de l'acte est propagé à la
        // situation de l'agent (jamais avant validation). Pour une sanction du 2e
        // degré : blocage de l'avancement, abaissement d'échelon, etc.
        // Branchement à implémenter avec les services carrière concernés.
        log.info("Sanction {} (n° {}) appliquée à l'agent {}.",
                sanction.getId(), sanction.getNumeroDecision(), sanction.getAgent().getId());

        return mapper.toDto(repository.save(sanction));
    }

    // -------------------------------------------------------------- HELPERS

    private Sanction findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sanction introuvable avec l'id " + id));
    }

    /** Garde de transition : le statut courant doit faire partie des statuts autorisés. */
    private void requireStatus(Sanction sanction, ActStatus... allowed) {
        for (ActStatus s : allowed) {
            if (sanction.getStatus() == s) return;
        }
        throw new BadRequestException(
                "Transition non autorisée depuis le statut " + sanction.getStatus().name() + ".");
    }

    private void validateDates(SanctionCreateUpdateRequest request) {
        if (request.getDateFin() != null && request.getDateEffet() != null
                && request.getDateFin().isBefore(request.getDateEffet())) {
            throw new BadRequestException("La date de fin doit être postérieure ou égale à la date d'effet.");
        }
        if (request.getDateFaute() != null && request.getDateEffet() != null
                && request.getDateFaute().isAfter(request.getDateEffet())) {
            throw new BadRequestException("La date de la faute doit précéder la date d'effet de la sanction.");
        }
    }

    /** Numéro de décision : « SA/<année>/<séquence> », ex. SA/2026/0001. */
    private String generateNumeroDecision() {
        int year = LocalDate.now().getYear();
        String prefix = "SA/" + year + "/";
        long next = repository.countByNumeroDecisionStartingWith(prefix) + 1;
        return prefix + String.format("%04d", next);
    }

    private void requireAdmin(String action) {
        if (!securityScope.isAdmin()) {
            throw new ForbiddenScopeException("Seul l'administrateur peut " + action + " une sanction.");
        }
    }

    private void touch(Sanction sanction) {
        sanction.setLastModifiedBy(currentUsername());
        sanction.setLastModifiedAt(LocalDateTime.now());
    }

    private String currentUsername() {
        var user = securityScope.currentUser();
        return user != null ? user.getUsername() : "system";
    }
}
