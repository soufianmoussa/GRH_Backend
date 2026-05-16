package com.example.sirh.modules.leave.service.impl;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.leave.dto.AdjustSoldeRequest;
import com.example.sirh.modules.leave.dto.AgentSoldeSummaryDto;
import com.example.sirh.modules.leave.dto.HistoriqueSoldeCongeDto;
import com.example.sirh.modules.leave.dto.InitializeSoldeRequest;
import com.example.sirh.modules.leave.dto.SoldeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.SoldeCongeDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.entity.HistoriqueSoldeCongeEntity;
import com.example.sirh.modules.leave.entity.SoldeCongeEntity;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.leave.enums.LeaveType;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.leave.enums.TypeOperationSoldeConge;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.leave.mapper.HistoriqueSoldeCongeMapper;
import com.example.sirh.modules.leave.mapper.SoldeCongeMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.leave.repository.HistoriqueSoldeCongeRepository;
import com.example.sirh.modules.leave.repository.SoldeCongeRepository;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.leave.service.SoldeCongeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SoldeCongeServiceImpl implements SoldeCongeService {

    private final SoldeCongeRepository soldeCongeRepository;
    private final HistoriqueSoldeCongeRepository historiqueRepository;
    private final AgentRepository agentRepository;
    private final AffectationAgentPosteRepository affectationRepository;
    private final SoldeCongeMapper mapper;
    private final HistoriqueSoldeCongeMapper historiqueMapper;
    private final ISecurityScopeService securityScope;

    // ───────────────────────── CREATE ─────────────────────────

    @Override
    @Transactional
    public SoldeCongeDto create(SoldeCongeCreateUpdateRequest request) {

        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agent introuvable, id=" + request.getAgentId()));

        boolean exists = soldeCongeRepository.existsByAgentIdAndAnneeAndTypeConge(
                request.getAgentId(), request.getAnnee(), request.getTypeConge());

        if (exists) {
            throw new ConflictException(
                    "Un solde de congé existe déjà pour l'agent id=" + request.getAgentId()
                            + ", année=" + request.getAnnee()
                            + ", type=" + request.getTypeConge().name());
        }

        SoldeCongeEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);

        return mapper.toDto(soldeCongeRepository.save(entity));
    }

    // ───────────────────────── UPDATE ─────────────────────────

    @Override
    @Transactional
    public SoldeCongeDto update(Long id, SoldeCongeCreateUpdateRequest request) {

        SoldeCongeEntity entity = soldeCongeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Solde de congé introuvable, id=" + id));

        if (!entity.getAgent().getId().equals(request.getAgentId())) {
            Agent agent = agentRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Agent introuvable, id=" + request.getAgentId()));
            entity.setAgent(agent);
        }

        boolean keyChanged = !entity.getAnnee().equals(request.getAnnee())
                || entity.getTypeConge() != request.getTypeConge()
                || !entity.getAgent().getId().equals(request.getAgentId());

        if (keyChanged) {
            boolean exists = soldeCongeRepository.existsByAgentIdAndAnneeAndTypeConge(
                    request.getAgentId(), request.getAnnee(), request.getTypeConge());

            if (exists) {
                throw new ConflictException(
                        "Un solde de congé existe déjà pour l'agent id=" + request.getAgentId()
                                + ", année=" + request.getAnnee()
                                + ", type=" + request.getTypeConge().name());
            }
        }

        int before = totalSolde(entity);
        mapper.updateEntityFromRequest(request, entity);
        SoldeCongeEntity saved = soldeCongeRepository.save(entity);

        int after = totalSolde(saved);
        if (before != after) {
            writeHistory(saved, TypeOperationSoldeConge.AJUSTEMENT,
                    before, after - before, after, "Mise à jour manuelle du solde");
        }

        return mapper.toDto(saved);
    }

    // ───────────────────────── READ ─────────────────────────

    @Override
    @Transactional(readOnly = true)
    public SoldeCongeDto findById(Long id) {
        SoldeCongeEntity entity = soldeCongeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Solde de congé introuvable, id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public SoldeCongeDto findByAgentAndYearAndType(Long agentId, Integer annee, LeaveType typeConge) {
        // Ownership: un agent ne peut lire que son propre solde; admin peut tout lire
        if (!securityScope.isAdmin()) {
            securityScope.requireOwnershipByAgentId(agentId);
        }
        return soldeCongeRepository
                .findByAgentIdAndAnneeAndTypeConge(agentId, annee, typeConge)
                .map(mapper::toDto)
                .orElseGet(() -> SoldeCongeDto.builder()
                        .agentId(agentId)
                        .annee(annee)
                        .typeConge(typeConge)
                        .joursBase(0)
                        .joursReportes(0)
                        .joursAjustement(0)
                        .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SoldeCongeDto> findByAgent(Long agentId) {
        if (!securityScope.isAdmin()) {
            securityScope.requireOwnershipByAgentId(agentId);
        }
        return soldeCongeRepository.findByAgentId(agentId)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SoldeCongeDto> findByAgentAndYear(Long agentId, Integer annee) {
        if (!securityScope.isAdmin()) {
            securityScope.requireOwnershipByAgentId(agentId);
        }
        return soldeCongeRepository.findByAgentIdAndAnnee(agentId, annee)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    // ───────────────────────── DELETE ─────────────────────────

    @Override
    @Transactional
    public void delete(Long id) {
        if (!soldeCongeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Solde de congé introuvable, id=" + id);
        }
        soldeCongeRepository.deleteById(id);
    }

    // ─────────────── ADMIN : Summary list ───────────────

    @Override
    @Transactional(readOnly = true)
    public List<AgentSoldeSummaryDto> findAgentsSoldesSummary(Integer annee, String search, Long uniteId) {

        int year = annee != null ? annee : LocalDate.now().getYear();
        String term = search == null ? "" : search.trim().toLowerCase();

        List<Agent> agents = agentRepository.findAll();

        List<AgentSoldeSummaryDto> result = new ArrayList<>();

        for (Agent agent : agents) {

            // Search filter (matricule / nom / prenom)
            if (!term.isEmpty()) {
                String matricule = agent.getMatricule() == null ? "" : agent.getMatricule().toLowerCase();
                String nom = agent.getNom() == null ? "" : agent.getNom().toLowerCase();
                String prenom = agent.getPrenom() == null ? "" : agent.getPrenom().toLowerCase();
                boolean match = matricule.contains(term) || nom.contains(term) || prenom.contains(term)
                        || (nom + " " + prenom).contains(term);
                if (!match) continue;
            }

            // Resolve current active affectation
            AffectationAgentPosteEntity aff = affectationRepository
                    .findByAgentIdAndStatut(agent.getId(), StatutAffectation.ACTIVE)
                    .orElse(null);

            String uniteLibelle = null;
            Long currentUniteId = null;
            String fonctionLibelle = null;

            if (aff != null && aff.getPoste() != null) {
                PosteEntity poste = aff.getPoste();
                if (poste.getUniteStructurelle() != null) {
                    uniteLibelle = poste.getUniteStructurelle().getLibelle();
                    currentUniteId = poste.getUniteStructurelle().getId();
                }
                if (poste.getFonction() != null) {
                    fonctionLibelle = poste.getFonction().getLibelle();
                }
            }

            // Filter by unite if specified
            if (uniteId != null && (currentUniteId == null || !currentUniteId.equals(uniteId))) {
                continue;
            }

            // Fetch soldes for year
            List<SoldeCongeEntity> soldes = soldeCongeRepository.findByAgentIdAndAnnee(agent.getId(), year);

            Map<LeaveType, Integer> soldesParType = new EnumMap<>(LeaveType.class);
            Map<LeaveType, SoldeCongeDto> detailsParType = new EnumMap<>(LeaveType.class);

            for (SoldeCongeEntity s : soldes) {
                soldesParType.put(s.getTypeConge(), totalSolde(s));
                detailsParType.put(s.getTypeConge(), mapper.toDto(s));
            }

            // Latest history entry date
            HistoriqueSoldeCongeEntity latest = historiqueRepository
                    .findFirstByAgentIdAndAnneeOrderByDateOperationDesc(agent.getId(), year);

            AgentSoldeSummaryDto dto = AgentSoldeSummaryDto.builder()
                    .agentId(agent.getId())
                    .matricule(agent.getMatricule())
                    .nom(agent.getNom())
                    .prenom(agent.getPrenom())
                    .uniteStructurelleId(currentUniteId)
                    .uniteStructurelle(uniteLibelle)
                    .fonction(fonctionLibelle)
                    .annee(year)
                    .soldesParType(soldesParType)
                    .detailsParType(detailsParType)
                    .dateDerniereMiseAJour(latest != null ? latest.getDateOperation() : null)
                    .build();

            result.add(dto);
        }

        result.sort(Comparator.comparing(
                (AgentSoldeSummaryDto a) -> a.getNom() == null ? "" : a.getNom())
                .thenComparing(a -> a.getPrenom() == null ? "" : a.getPrenom()));

        return result;
    }

    // ─────────────── ADMIN : Initialize ───────────────

    @Override
    @Transactional
    public SoldeCongeDto initialize(InitializeSoldeRequest request) {

        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agent introuvable, id=" + request.getAgentId()));

        SoldeCongeEntity entity = soldeCongeRepository
                .findByAgentIdAndAnneeAndTypeConge(
                        request.getAgentId(), request.getAnnee(), request.getTypeConge())
                .orElse(null);

        int before = entity != null ? totalSolde(entity) : 0;

        boolean premierAnnee = Boolean.TRUE.equals(request.getPremierAnneeEligible());

        if (entity == null) {
            entity = SoldeCongeEntity.builder()
                    .agent(agent)
                    .annee(request.getAnnee())
                    .typeConge(request.getTypeConge())
                    .joursBase(request.getJoursBase())
                    .joursReportes(0)
                    .joursAjustement(0)
                    .ouvertLe(LocalDate.now())
                    .premierAnneeEligible(premierAnnee)
                    .build();
        } else {
            entity.setJoursBase(request.getJoursBase());
            entity.setJoursReportes(0);
            entity.setJoursAjustement(0);
            entity.setOuvertLe(LocalDate.now());
            entity.setPremierAnneeEligible(premierAnnee);
        }

        SoldeCongeEntity saved = soldeCongeRepository.save(entity);
        int after = totalSolde(saved);

        writeHistory(saved, TypeOperationSoldeConge.INITIALISATION,
                before, after - before, after,
                request.getCommentaire() != null ? request.getCommentaire() : "Initialisation du solde");

        return mapper.toDto(saved);
    }

    // ─────────────── ADMIN : Adjust (add/subtract/adjust) ───────────────

    @Override
    @Transactional
    public SoldeCongeDto adjust(AdjustSoldeRequest request) {

        if (request.getTypeOperation() == TypeOperationSoldeConge.INITIALISATION) {
            throw new BadRequestException(
                    "Pour initialiser un solde, utilisez l'endpoint /initialize.");
        }

        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agent introuvable, id=" + request.getAgentId()));

        SoldeCongeEntity entity = soldeCongeRepository
                .findByAgentIdAndAnneeAndTypeConge(
                        request.getAgentId(), request.getAnnee(), request.getTypeConge())
                .orElseGet(() -> SoldeCongeEntity.builder()
                        .agent(agent)
                        .annee(request.getAnnee())
                        .typeConge(request.getTypeConge())
                        .joursBase(0)
                        .joursReportes(0)
                        .joursAjustement(0)
                        .ouvertLe(LocalDate.now())
                        .premierAnneeEligible(false)
                        .build());

        int before = totalSolde(entity);
        int jours = request.getNombreJours();
        int variation;

        switch (request.getTypeOperation()) {
            case AJOUT -> {
                entity.setJoursAjustement((entity.getJoursAjustement() == null ? 0 : entity.getJoursAjustement()) + jours);
                variation = jours;
            }
            case DEDUCTION -> {
                int newTotal = before - jours;
                if (newTotal < 0) {
                    throw new BadRequestException(
                            "Déduction impossible : le solde ne peut pas devenir négatif (actuel=" + before + ").");
                }
                entity.setJoursAjustement((entity.getJoursAjustement() == null ? 0 : entity.getJoursAjustement()) - jours);
                variation = -jours;
            }
            case AJUSTEMENT -> {
                // Set absolute value
                int delta = jours - before;
                entity.setJoursAjustement((entity.getJoursAjustement() == null ? 0 : entity.getJoursAjustement()) + delta);
                variation = delta;
            }
            default -> throw new BadRequestException("Type d'opération invalide.");
        }

        SoldeCongeEntity saved = soldeCongeRepository.save(entity);
        int after = totalSolde(saved);

        writeHistory(saved, request.getTypeOperation(), before, variation, after,
                request.getCommentaire());

        return mapper.toDto(saved);
    }

    // ─────────────── ADMIN : History ───────────────

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueSoldeCongeDto> findHistoryByAgent(Long agentId, Integer annee) {
        List<HistoriqueSoldeCongeEntity> entries = (annee != null)
                ? historiqueRepository.findByAgentIdAndAnneeOrderByDateOperationDesc(agentId, annee)
                : historiqueRepository.findByAgentIdOrderByDateOperationDesc(agentId);

        return entries.stream().map(historiqueMapper::toDto).toList();
    }

    // ─────────────── Helpers ───────────────

    private int totalSolde(SoldeCongeEntity entity) {
        int base = entity.getJoursBase() == null ? 0 : entity.getJoursBase();
        int reportes = entity.getJoursReportes() == null ? 0 : entity.getJoursReportes();
        int ajust = entity.getJoursAjustement() == null ? 0 : entity.getJoursAjustement();
        return base + reportes + ajust;
    }

    private void writeHistory(SoldeCongeEntity solde,
                              TypeOperationSoldeConge operation,
                              int before,
                              int variation,
                              int after,
                              String commentaire) {

        String updatedBy;
        try {
            updatedBy = securityScope.currentUser().getUsername();
        } catch (Exception e) {
            updatedBy = "system";
        }

        HistoriqueSoldeCongeEntity hist = HistoriqueSoldeCongeEntity.builder()
                .agent(solde.getAgent())
                .annee(solde.getAnnee())
                .typeConge(solde.getTypeConge())
                .typeOperation(operation)
                .ancienneValeur(before)
                .variation(variation)
                .nouvelleValeur(after)
                .commentaire(commentaire)
                .updatedBy(updatedBy)
                .build();

        historiqueRepository.save(hist);
    }
}
