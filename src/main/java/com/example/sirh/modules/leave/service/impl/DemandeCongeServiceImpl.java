package com.example.sirh.modules.leave.service.impl;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.leave.criteria.DemandeCongeCriteria;
import com.example.sirh.modules.leave.dto.DemandeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.DemandeCongeDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.entity.DemandeCongeEntity;
import com.example.sirh.modules.leave.entity.HistoriqueSoldeCongeEntity;
import com.example.sirh.modules.leave.entity.SoldeCongeEntity;
import com.example.sirh.modules.leave.entity.TypeCongeEntity;
import com.example.sirh.modules.leave.enums.LeaveStatus;
import com.example.sirh.modules.leave.enums.TypeOperationSoldeConge;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ForbiddenScopeException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.leave.mapper.DemandeCongeMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.leave.repository.HistoriqueSoldeCongeRepository;
import com.example.sirh.modules.leave.repository.SoldeCongeRepository;
import com.example.sirh.modules.leave.repository.TypeCongeRepository;
import com.example.sirh.modules.leave.service.DemandeCongeService;
import com.example.sirh.modules.leave.service.WorkingDaysCalculator;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.example.sirh.modules.leave.specification.DemandeCongeSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class DemandeCongeServiceImpl implements DemandeCongeService {

    private final DemandeCongeRepository demandeCongeRepository;
    private final SoldeCongeRepository soldeCongeRepository;
    private final HistoriqueSoldeCongeRepository historiqueSoldeRepository;
    private final TypeCongeRepository typeCongeRepository;
    private final AgentRepository agentRepository;
    private final MinioStorageService minioStorageService;
    private final WorkingDaysCalculator workingDaysCalculator;
    private final DemandeCongeMapper mapper;
    private final ISecurityScopeService scopeService;

    /** Statuses that reserve calendar time and must be checked for overlap. */
    private static final Set<LeaveStatus> ACTIVE_OVERLAP_STATUSES = EnumSet.of(LeaveStatus.EN_ATTENTE,
            LeaveStatus.APPROUVEE);

    // ───────────────────────── READ ─────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<DemandeCongeDto> findAll(DemandeCongeCriteria criteria, Pageable pageable) {
        // Role-based scope:
        // - ADMIN → null → no scope predicate (full visibility)
        // - RESPONSABLE_UNITE → own id + every active agent in any unit they manage
        // - AGENT → own id only
        // The scope is pushed into the SQL WHERE clause so pagination counts
        // (totalElements / totalPages) stay accurate and no rows leave the DB
        // beyond what the caller is allowed to see.
        Set<Long> allowedAgentIds = scopeService.allowedAgentIds();

        Specification<DemandeCongeEntity> spec = DemandeCongeSpecification
                .build(criteria)
                .and(DemandeCongeSpecification.withScope(allowedAgentIds));

        return demandeCongeRepository.findAll(spec, pageable).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public DemandeCongeDto findById(Long id) {
        DemandeCongeEntity entity = demandeCongeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande de conge introuvable, id=" + id));
        scopeService.requireOwnershipByAgentId(entity.getAgent().getId());
        return mapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeCongeDto> findByAgent(Long agentId) {
        // Verify the caller is allowed to see this agent's data
        scopeService.requireOwnershipByAgentId(agentId);
        return demandeCongeRepository.findByAgentId(agentId)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    // ───────────────────────── CREATE ─────────────────────────

    @Override
    @Transactional
    public DemandeCongeDto create(DemandeCongeCreateUpdateRequest request) {

        // 1. Resolve Agent
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agent introuvable, id=" + request.getAgentId()));

        // 2. Scope check: can only create leave for agents in your scope
        scopeService.requireOwnershipByAgentId(agent.getId());

        // 3. Load type configuration from DB (le type doit exister ET etre propose)
        TypeCongeEntity typeConfig = resolveActiveTypeConfig(request.getType());

        // 4. Validate dates
        validateDates(request.getDateDebut(), request.getDateFin());

        // 5. Compute working-day duration
        int duree = calculateWorkingDays(request.getDateDebut(), request.getDateFin());

        // 6. Validate type-specific rules
        validateTypeRules(typeConfig, duree, request.getDateDebut());

        // 7. Detect overlap with the agent's existing active requests
        checkNoOverlap(agent.getId(), request.getDateDebut(), request.getDateFin(), null);

        // 8. Check leave balance (deductible types only)
        if (Boolean.TRUE.equals(typeConfig.getDeductible())) {
            int annee = request.getDateDebut().getYear();
            checkLeaveBalance(agent.getId(), request.getType(), annee, duree);
        }

        // 9. Build entity
        DemandeCongeEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);
        entity.setDuree(duree);
        entity.setStatut(LeaveStatus.EN_ATTENTE);
        entity.setDateCreation(LocalDate.now());

        return mapper.toDto(demandeCongeRepository.save(entity));
    }

    // ───────────────────────── UPDATE ─────────────────────────

    @Override
    @Transactional
    public DemandeCongeDto update(Long id, DemandeCongeCreateUpdateRequest request) {

        DemandeCongeEntity entity = demandeCongeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Demande de conge introuvable, id=" + id));

        // Scope check
        scopeService.requireOwnershipByAgentId(entity.getAgent().getId());

        // Allowed source statuses for modification:
        //  - EN_ATTENTE : standard edit, no workflow disruption
        //  - APPROUVEE  : re-submission flow; if the change impacts the balance
        //                 (type / dates), we restore the previously deducted
        //                 days and revert the demande to EN_ATTENTE so the
        //                 admin re-approves with the new figures.
        // Terminal statuses (REJETEE / ANNULEE) remain immutable.
        LeaveStatus previousStatut = entity.getStatut();
        if (previousStatut != LeaveStatus.EN_ATTENTE && previousStatut != LeaveStatus.APPROUVEE) {
            throw new BadRequestException(
                    "Impossible de modifier une demande dont le statut est : " + previousStatut.name());
        }

        // Snapshot the original demande BEFORE any mutation so a later balance
        // restoration always credits the correct (previous) agent / type / year.
        Agent previousAgent = entity.getAgent();
        String previousType = entity.getType();
        LocalDate previousDateDebut = entity.getDateDebut();
        LocalDate previousDateFin = entity.getDateFin();
        int previousDuree = nz(entity.getDuree());

        // Resolve Agent if it changed
        if (!entity.getAgent().getId().equals(request.getAgentId())) {
            Agent agent = agentRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Agent introuvable, id=" + request.getAgentId()));
            scopeService.requireOwnershipByAgentId(agent.getId());
            entity.setAgent(agent);
        }

        // Load type configuration from DB (le type doit exister ET etre propose)
        TypeCongeEntity typeConfig = resolveActiveTypeConfig(request.getType());

        // Validate dates
        validateDates(request.getDateDebut(), request.getDateFin());

        // Recompute duration
        int duree = calculateWorkingDays(request.getDateDebut(), request.getDateFin());

        // Validate type-specific rules
        validateTypeRules(typeConfig, duree, request.getDateDebut());

        // Detect overlap with the agent's existing active requests, excluding self
        checkNoOverlap(request.getAgentId(), request.getDateDebut(), request.getDateFin(), id);

        // Did the caller change any field that impacts balance accounting?
        // Comparing against the snapshot is correct even after entity mutation.
        boolean balanceImpactingChange =
                previousType != request.getType()
                || !previousDateDebut.equals(request.getDateDebut())
                || !previousDateFin.equals(request.getDateFin())
                || !previousAgent.getId().equals(request.getAgentId());

        // Re-submission flow: if the demande was APPROUVEE and the change is
        // balance-impacting, restore the previously deducted days (locked) and
        // revert the workflow to EN_ATTENTE so the admin re-approves.
        // The restoration uses the *previous* agent / type / year / duree
        // because the deduction was applied with those values.
        if (previousStatut == LeaveStatus.APPROUVEE && balanceImpactingChange) {
            TypeCongeEntity previousTypeConfig = resolveTypeConfig(previousType);
            if (Boolean.TRUE.equals(previousTypeConfig.getDeductible())) {
                applySoldeVariation(previousAgent, previousType,
                        previousDateDebut.getYear(), +previousDuree,
                        TypeOperationSoldeConge.AJOUT,
                        "Modification demande #" + entity.getId() + " : restitution avant re-soumission");
            }
            entity.setStatut(LeaveStatus.EN_ATTENTE);
        }

        // Re-check balance with the new figures, excluding this request's own
        // pending days. After the optional revert above, the demande is back
        // to EN_ATTENTE so its old contribution is no longer double-counted.
        if (Boolean.TRUE.equals(typeConfig.getDeductible())) {
            int annee = request.getDateDebut().getYear();
            checkLeaveBalance(request.getAgentId(), request.getType(), annee, duree, id);
        }

        // Apply changes
        mapper.updateEntityFromRequest(request, entity);
        entity.setDuree(duree);

        return mapper.toDto(demandeCongeRepository.save(entity));
    }

    // ───────────────────────── WORKFLOW TRANSITIONS ─────────────────────────

    @Override
    @Transactional
    public DemandeCongeDto approve(Long id) {
        DemandeCongeEntity entity = demandeCongeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande de conge introuvable, id=" + id));

        // Seul ADMIN peut approuver (workflow simplifié Agent/Admin)
        if (!scopeService.isAdmin()) {
            throw new ForbiddenScopeException("Seul l'administrateur peut approuver une demande de congé.");
        }

        if (entity.getStatut() != LeaveStatus.EN_ATTENTE) {
            throw new BadRequestException(
                    "Seules les demandes en attente peuvent etre approuvees. Statut actuel : "
                            + entity.getStatut().name());
        }

        // Load type configuration from DB
        TypeCongeEntity typeConfig = resolveTypeConfig(entity.getType());

        // Re-verify balance before approving (prevents overbooking from concurrent
        // approvals).
        // Exclude THIS request from pending count since it's about to become APPROVED.
        if (Boolean.TRUE.equals(typeConfig.getDeductible())) {
            int annee = entity.getDateDebut().getYear();
            checkLeaveBalance(entity.getAgent().getId(), entity.getType(), annee,
                    entity.getDuree(), entity.getId());
        }

        entity.setStatut(LeaveStatus.APPROUVEE);
        DemandeCongeEntity saved = demandeCongeRepository.save(entity);

        // Décompte du solde pour les types décomptables
        if (Boolean.TRUE.equals(typeConfig.getDeductible())) {
            deductBalanceOnApproval(saved);
        }

        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public DemandeCongeDto reject(Long id) {
        DemandeCongeEntity entity = demandeCongeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande de conge introuvable, id=" + id));

        // Seul ADMIN peut refuser
        if (!scopeService.isAdmin()) {
            throw new ForbiddenScopeException("Seul l'administrateur peut refuser une demande de congé.");
        }

        if (entity.getStatut() != LeaveStatus.EN_ATTENTE) {
            throw new BadRequestException(
                    "Seules les demandes en attente peuvent etre rejetees. Statut actuel : "
                            + entity.getStatut().name());
        }

        entity.setStatut(LeaveStatus.REJETEE);
        return mapper.toDto(demandeCongeRepository.save(entity));
    }

    @Override
    @Transactional
    public DemandeCongeDto cancel(Long id) {
        DemandeCongeEntity entity = demandeCongeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande de conge introuvable, id=" + id));

        // Ownership: agent propriétaire ou admin
        scopeService.requireOwnershipByAgentId(entity.getAgent().getId());

        LeaveStatus previous = entity.getStatut();

        // Règles d'annulation :
        // - EN_ATTENTE : agent ou admin peut annuler
        // - APPROUVEE : uniquement admin (restitution du solde)
        // - Autres statuts : interdit
        if (previous == LeaveStatus.EN_ATTENTE) {
            entity.setStatut(LeaveStatus.ANNULEE);
        } else if (previous == LeaveStatus.APPROUVEE) {
            if (!scopeService.isAdmin()) {
                throw new ForbiddenScopeException(
                        "Seul l'administrateur peut annuler une demande déjà approuvée.");
            }
            entity.setStatut(LeaveStatus.ANNULEE);
            TypeCongeEntity typeConfig = resolveTypeConfig(entity.getType());
            if (Boolean.TRUE.equals(typeConfig.getDeductible())) {
                restoreBalanceOnCancellation(entity);
            }
        } else {
            throw new BadRequestException(
                    "Impossible d'annuler une demande au statut : " + previous.name());
        }

        return mapper.toDto(demandeCongeRepository.save(entity));
    }

    // ───────────────────────── DELETE ─────────────────────────

    @Override
    @Transactional
    public void delete(Long id) {
        DemandeCongeEntity entity = demandeCongeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande de conge introuvable, id=" + id));

        scopeService.requireOwnershipByAgentId(entity.getAgent().getId());

        // Delete files from MinIO before cascade removes DB rows
        entity.getDocuments().forEach(doc -> {
            try {
                minioStorageService.deleteFile(doc.getBucketName(), doc.getObjectName());
            } catch (Exception e) {
                log.warn("Failed to delete file '{}' from MinIO, it will be orphaned", doc.getObjectName(), e);
            }
        });

        demandeCongeRepository.delete(entity);
    }

    // ═══════════════════════════════════════════════════════════
    // PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════

    /**
     * Résout la configuration d'un type de congé à partir de son code.
     *
     * <p>Les types étant administrables, le code porté par une demande n'est plus garanti par une
     * énumération : c'est ici qu'il est validé. Un code inconnu est une erreur de saisie du client
     * (400), pas une anomalie serveur.</p>
     */
    private TypeCongeEntity resolveTypeConfig(String type) {
        if (type == null || type.isBlank()) {
            throw new BadRequestException("Le type de congé est obligatoire.");
        }
        return typeCongeRepository.findByCode(type.trim().toUpperCase())
                .orElseThrow(() -> new BadRequestException(
                        "Le type de congé « " + type + " » n'existe pas."));
    }

    /**
     * Un type désactivé n'est plus proposé pour de NOUVELLES demandes, mais les demandes déjà
     * déposées restent traitables (approbation, refus, annulation) : désactiver un type ne doit
     * pas bloquer l'historique en cours.
     */
    private TypeCongeEntity resolveActiveTypeConfig(String type) {
        TypeCongeEntity config = resolveTypeConfig(type);
        if (!Boolean.TRUE.equals(config.getActive())) {
            throw new BadRequestException(
                    "Le type de congé « " + config.getLabel() + " » n'est plus proposé.");
        }
        return config;
    }

    /**
     * Validates type-specific business rules: max duration and minimum advance
     * notice.
     */
    private void validateTypeRules(TypeCongeEntity typeConfig, int duree, LocalDate dateDebut) {
        if (typeConfig.getMaxDurationDays() != null && duree > typeConfig.getMaxDurationDays()) {
            throw new BadRequestException(
                    "La durée demandée (" + duree + " jours) dépasse le maximum autorisé ("
                            + typeConfig.getMaxDurationDays() + " jours) pour le type "
                            + typeConfig.getLabel() + ".");
        }

        if (typeConfig.getMinAdvanceNoticeDays() != null) {
            long daysUntilStart = ChronoUnit.DAYS.between(LocalDate.now(), dateDebut);
            if (daysUntilStart < typeConfig.getMinAdvanceNoticeDays()) {
                throw new BadRequestException(
                        "Le type " + typeConfig.getLabel() + " nécessite un préavis d'au moins "
                                + typeConfig.getMinAdvanceNoticeDays() + " jours. Jours restants avant début : "
                                + daysUntilStart + ".");
            }
        }
    }

    private void validateDates(LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new BadRequestException(
                    "La date de fin doit etre posterieure ou egale a la date de debut");
        }
    }

    private int calculateWorkingDays(LocalDate start, LocalDate end) {
        int workingDays = workingDaysCalculator.calculateWorkingDays(start, end);

        if (workingDays == 0) {
            throw new BadRequestException(
                    "La periode selectionnee ne contient aucun jour ouvrable");
        }

        return workingDays;
    }

    /**
     * Rejects a request whose date range intersects an existing active request
     * for the same agent. Active = EN_ATTENTE or APPROUVEE; REJETEE / ANNULEE
     * are ignored. Pass {@code excludeId = null} on create, or the entity id on
     * update so a request never overlaps itself.
     * <p>
     * Throws {@link ConflictException} which the global exception handler maps
     * to HTTP 409 Conflict.
     */
    private void checkNoOverlap(Long agentId, LocalDate dateDebut, LocalDate dateFin, Long excludeId) {
        // Sentinel id: -1 cannot match any persisted row, so passing it
        // disables the self-exclusion when called from create().
        long exclude = (excludeId != null) ? excludeId : -1L;

        boolean overlaps = demandeCongeRepository.existsOverlapping(
                agentId, dateDebut, dateFin, ACTIVE_OVERLAP_STATUSES, exclude);

        if (overlaps) {
            throw new ConflictException(
                    "Chevauchement détecté : une demande de congé en attente ou approuvée"
                            + " couvre déjà tout ou partie de la période "
                            + dateDebut + " → " + dateFin + ".");
        }
    }

    /**
     * Vérifie qu'une nouvelle demande peut être créée sans dépasser le solde
     * restant.
     * Uses pessimistic locking on the solde row to prevent concurrent overbooking.
     * Pending (EN_ATTENTE) requests are included in the reserved total.
     */
    private void checkLeaveBalance(Long agentId, String type, int annee, int requestedDuree) {
        checkLeaveBalance(agentId, type, annee, requestedDuree, null);
    }

    /**
     * Overload that excludes a specific request from the pending sum
     * (used when updating an existing request so its own duration is not
     * double-counted).
     */
    private void checkLeaveBalance(Long agentId, String type, int annee, int requestedDuree, Long excludeRequestId) {

        // Pessimistic lock: prevents concurrent create/approve from reading stale
        // balance
        SoldeCongeEntity solde = soldeCongeRepository
                .findByAgentIdAndAnneeAndTypeCongeForUpdate(agentId, annee, type)
                .orElse(null);

        int totalAllowed = (solde == null) ? 0
                : (nz(solde.getJoursBase()) + nz(solde.getJoursReportes()) + nz(solde.getJoursAjustement()));

        int pendingDays;
        if (excludeRequestId != null) {
            pendingDays = nz(demandeCongeRepository
                    .sumPendingDaysByAgentAndTypeAndYearExcluding(agentId, type, annee, excludeRequestId));
        } else {
            pendingDays = nz(demandeCongeRepository
                    .sumPendingDaysByAgentAndTypeAndYear(agentId, type, annee));
        }

        int remaining = totalAllowed - pendingDays;

        if (requestedDuree > remaining) {
            throw new BadRequestException(
                    "Solde de congé insuffisant. Jours restants : " + remaining
                            + ", jours demandés : " + requestedDuree);
        }
    }

    /** Décompte effectif du solde au moment de l'approbation. */
    private void deductBalanceOnApproval(DemandeCongeEntity demande) {
        applySoldeVariation(demande.getAgent(), demande.getType(),
                demande.getDateDebut().getYear(), -demande.getDuree(),
                TypeOperationSoldeConge.DEDUCTION,
                "Approbation demande #" + demande.getId());
    }

    /** Restitution du solde quand une demande APPROUVEE est annulée par l'admin. */
    private void restoreBalanceOnCancellation(DemandeCongeEntity demande) {
        applySoldeVariation(demande.getAgent(), demande.getType(),
                demande.getDateDebut().getYear(), +demande.getDuree(),
                TypeOperationSoldeConge.AJOUT,
                "Annulation demande #" + demande.getId());
    }

    /**
     * Applies a signed day-count variation to the agent's solde row, writes
     * the corresponding history entry, and returns.
     * <p>
     * Takes primitives rather than a {@link DemandeCongeEntity} so callers
     * can operate on a *previous* snapshot (e.g. re-submission of a modified
     * APPROUVEE request that needs the balance restored to its old agent /
     * type / year before mutation).
     * <p>
     * Always acquires a PESSIMISTIC_WRITE lock on the solde row before
     * read-modify-write so two concurrent approvals or cancellations cannot
     * race and produce an inconsistent balance. When the row does not yet
     * exist, it is created inside the same transaction; the unique constraint
     * {@code (agent_id, annee, type_conge)} on {@code soldes_conges} is the
     * last-resort guard against a concurrent insert.
     */
    private void applySoldeVariation(Agent agent,
                                     String type,
                                     int annee,
                                     int variation,
                                     TypeOperationSoldeConge operation,
                                     String commentaire) {
        SoldeCongeEntity solde = soldeCongeRepository
                .findByAgentIdAndAnneeAndTypeCongeForUpdate(agent.getId(), annee, type)
                .orElseGet(() -> createEmptySolde(agent, annee, type));

        int before = nz(solde.getJoursBase()) + nz(solde.getJoursReportes()) + nz(solde.getJoursAjustement());
        solde.setJoursAjustement(nz(solde.getJoursAjustement()) + variation);
        SoldeCongeEntity saved = soldeCongeRepository.save(solde);
        int after = nz(saved.getJoursBase()) + nz(saved.getJoursReportes()) + nz(saved.getJoursAjustement());

        writeSoldeHistory(saved, operation, before, variation, after, commentaire);
    }

    private SoldeCongeEntity createEmptySolde(Agent agent, int annee, String type) {
        SoldeCongeEntity s = new SoldeCongeEntity();
        s.setAgent(agent);
        s.setAnnee(annee);
        s.setTypeConge(type);
        s.setJoursBase(0);
        s.setJoursReportes(0);
        s.setJoursAjustement(0);
        return s;
    }

    private void writeSoldeHistory(SoldeCongeEntity solde, TypeOperationSoldeConge op,
            int before, int variation, int after, String commentaire) {
        HistoriqueSoldeCongeEntity h = HistoriqueSoldeCongeEntity.builder()
                .agent(solde.getAgent())
                .annee(solde.getAnnee())
                .typeConge(solde.getTypeConge())
                .typeOperation(op)
                .ancienneValeur(before)
                .variation(variation)
                .nouvelleValeur(after)
                .commentaire(commentaire)
                .updatedBy(scopeService.currentUser() != null
                        ? scopeService.currentUser().getUsername()
                        : "system")
                .build();
        historiqueSoldeRepository.save(h);
    }

    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }
}
