package com.example.sirh.modules.agent.service.impl;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.repository.UserRepository;
import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.agent.criteria.AgentCriteria;
import com.example.sirh.modules.agent.dto.AgentDTO;
import com.example.sirh.modules.agent.dto.AgentTravailDto;
import com.example.sirh.modules.agent.entity.Adresse;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.enums.AgentStatus;
import com.example.sirh.modules.agent.enums.TypeAdresse;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.organization.entity.ResponsableUniteEntity;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.agent.mapper.AgentMapper;
import com.example.sirh.modules.agent.repository.*;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.leave.repository.HistoriqueSoldeCongeRepository;
import com.example.sirh.modules.leave.repository.SoldeCongeRepository;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.ResponsableUniteRepository;
import com.example.sirh.modules.career.repository.MouvementRepository;
import com.example.sirh.modules.skills.repository.CompetenceNotationRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.agent.service.AgentService;
import com.example.sirh.modules.leave.service.SoldeCongeInitializationService;
import com.example.sirh.modules.agent.specification.AgentSpecification;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AgentServiceImpl implements AgentService {

    private final AgentRepository agentRepository;
    private final AgentMapper agentMapper;
    private final ISecurityScopeService scopeService;
    private final SoldeCongeInitializationService soldeInitializationService;

    // Repositories needed for cascade delete
    private final AffectationAgentPosteRepository affectationRepository;
    private final ResponsableUniteRepository responsableUniteRepository;
    private final DemandeCongeRepository demandeCongeRepository;
    private final SoldeCongeRepository soldeCongeRepository;
    private final HistoriqueSoldeCongeRepository historiqueSoldeRepository;
    private final MouvementRepository mouvementRepository;
    private final CompetenceNotationRepository competenceNotationRepository;
    private final StoredFileRepository storedFileRepository;
    private final AgentDocumentRepository agentDocumentRepository;
    private final AdresseRepository adresseRepository;
    private final CoordonneesBancairesRepository coordonneesBancairesRepository;
    private final CoordonneesProfessionnellesRepository coordonneesProfessionnellesRepository;
    private final ConjointRepository conjointRepository;
    private final EnfantRepository enfantRepository;
    private final UserRepository userRepository;

    @Override
    public AgentDTO create(AgentDTO dto) {
        if (agentRepository.existsByMatricule(dto.matricule())) {
            throw new BadRequestException("Ce matricule existe deja");
        }
        if (agentRepository.existsByCin(dto.cin())) {
            throw new BadRequestException("Ce CIN existe deja");
        }
        Agent entity = agentMapper.toEntity(dto);
        entity.setStatus(AgentStatus.INCOMPLETE);
        Agent saved = agentRepository.save(entity);

        // Initialisation automatique des soldes de congé pour l'année courante.
        // On encapsule pour qu'une erreur d'init ne casse pas la création de l'agent.
        try {
            soldeInitializationService.initializeForAgent(saved.getId(), null, false);
        } catch (Exception ex) {
            log.error("Echec d'initialisation des soldes pour le nouvel agent id={} : {}",
                    saved.getId(), ex.getMessage(), ex);
        }

        return agentMapper.toDto(saved);
    }

    @Override
    public AgentDTO update(Long id, AgentDTO dto) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id " + id));

        scopeService.requireOwnershipByAgentId(id);

        agent.setMatricule(dto.matricule());
        agent.setDateTutorat(dto.dateTutorat());
        agent.setNumEnfant(dto.numEnfant());
        agent.setNom(dto.nom());
        agent.setPrenom(dto.prenom());
        agent.setSexe(dto.sexe());
        agent.setDateNaissance(dto.dateNaissance());
        agent.setNomTuteurAr(dto.nomTuteurAr());
        agent.setPrenomTuteurAr(dto.prenomTuteurAr());
        agent.setCin(dto.cin());
        agent.setPprTuteur(dto.pprTuteur());
        agent.setAdresse(dto.adresse());
        agent.setCodePostal(dto.codePostal());
        agent.setVille(dto.ville());
        return agentMapper.toDto(agentRepository.save(agent));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgentDTO> findAll() {
        Set<Long> allowed = scopeService.allowedAgentIds();
        List<AgentDTO> dtos = (allowed == null)
                ? agentMapper.toDtoList(agentRepository.findAll())
                : agentRepository.findAllById(allowed).stream()
                        .map(agentMapper::toDto)
                        .toList();
        return enrichVilleFromAdresses(dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public AgentDTO findById(Long id) {
        AgentDTO dto = agentRepository.findById(id)
                .map(agentMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id " + id));
        scopeService.requireOwnershipByAgentId(id);
        return enrichVilleFromAdresses(List.of(dto)).get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgentDTO> search(AgentCriteria criteria) {
        Set<Long> allowed = scopeService.allowedAgentIds();
        List<Agent> results = agentRepository
                .findAll(AgentSpecification.withCriteria(criteria));

        if (allowed != null) {
            results = results.stream()
                    .filter(a -> allowed.contains(a.getId()))
                    .toList();
        }

        return enrichVilleFromAdresses(results.stream()
                .map(agentMapper::toDto)
                .toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgentDTO> findAgentsByUniteId(Long uniteId) {
        return enrichVilleFromAdresses(agentRepository.findAgentsByUniteId(uniteId).stream()
                .map(agentMapper::toDto)
                .toList());
    }


    private List<AgentDTO> enrichVilleFromAdresses(List<AgentDTO> dtos) {
        if (dtos.isEmpty()) return dtos;

        List<Long> agentIds = dtos.stream().map(AgentDTO::id).filter(java.util.Objects::nonNull).toList();
        if (agentIds.isEmpty()) return dtos;

        Map<Long, String> villesByAgent = resolveVillesByAgent(agentIds);

        return dtos.stream()
                .map(dto -> {
                    String resolved = villesByAgent.get(dto.id());
                    if (resolved == null) return dto;
                    return new AgentDTO(
                            dto.id(), dto.matricule(), dto.dateTutorat(), dto.numEnfant(),
                            dto.nom(), dto.prenom(), dto.sexe(), dto.dateNaissance(),
                            dto.nomTuteurAr(), dto.prenomTuteurAr(), dto.cin(), dto.pprTuteur(),
                            dto.adresse(), dto.codePostal(), resolved, dto.status(), dto.grade(),
                            dto.echelle(), dto.echelon());
                })
                .toList();
    }

    private Map<Long, String> resolveVillesByAgent(Collection<Long> agentIds) {
        Map<Long, String> result = new HashMap<>();
        List<Adresse> adresses = adresseRepository.findAllByAgent_IdInOrderByAgent_IdAscTypeAscIdAsc(agentIds);
        for (Adresse a : adresses) {
            if (a.getVille() == null || a.getVille().isBlank()) continue;
            Long agentId = a.getAgent().getId();
            // PRINCIPALE wins; otherwise the first non-blank ville we encounter is kept.
            if (a.getType() == TypeAdresse.PRINCIPALE) {
                result.put(agentId, a.getVille());
            } else {
                result.putIfAbsent(agentId, a.getVille());
            }
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAssignedToPoste(Long agentId) {
        return affectationRepository.existsByAgentIdAndStatut(agentId, StatutAffectation.ACTIVE);
    }

    @Override
    public void delete(Long id) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable (id " + id + ")"));

        // Block deletion if agent is actively assigned to a poste
        if (affectationRepository.existsByAgentIdAndStatut(id, StatutAffectation.ACTIVE)) {
            throw new ConflictException(
                    "Impossible de supprimer cet agent : il est actuellement affecte a un poste. "
                    + "Veuillez d'abord le desaffecter avant de le supprimer.");
        }

        // --- Cascade delete all related data in correct order ---

        // 1. Stored files (profile pictures, attached documents, ...)
        //    Must run before agent_documents since stored_files has a FK to it.
        storedFileRepository.deleteAllByAgentId(id);

        // 1.b Generic agent documents (CIN, passeport, ...)
        agentDocumentRepository.deleteAllByAgent_Id(id);

        // 2. Conge-related: historique -> demandes -> soldes
        historiqueSoldeRepository.deleteAllByAgentId(id);
        demandeCongeRepository.deleteAllByAgentId(id);
        soldeCongeRepository.deleteAllByAgentId(id);

        // 3. Organisational: responsable + affectations (non-active)
        responsableUniteRepository.deleteAllByAgentId(id);
        affectationRepository.deleteAllByAgentId(id);

        // 4. Mouvements, competences
        mouvementRepository.deleteAllByAgentId(id);
        competenceNotationRepository.deleteAllByAgentId(id);

        // 5. Unlink users (set agent_id = null, don't delete the user)
        for (User user : userRepository.findByAgentId(id)) {
            user.setAgent(null);
            userRepository.save(user);
        }

        // 6. Sub-entities with DB CASCADE (explicit cleanup for safety)
        enfantRepository.deleteAllByAgent_Id(id);
        adresseRepository.deleteAllByAgent_Id(id);
        conjointRepository.deleteByAgent_Id(id);
        coordonneesBancairesRepository.deleteByAgent_Id(id);
        coordonneesProfessionnellesRepository.deleteByAgent_Id(id);

        // 7. Finally, delete the agent
        agentRepository.delete(agent);
        log.info("Agent id={} (matricule={}) supprime avec toutes ses donnees associees", id, agent.getMatricule());
    }

    @Override
    @Transactional(readOnly = true)
    public AgentTravailDto findTravail(Long agentId) {
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable (id " + agentId + ")"));

        AgentTravailDto.AgentSummary agentSummary = toSummary(agent, null);

        Optional<AffectationAgentPosteEntity> activeOpt =
                affectationRepository.findByAgentIdAndStatut(agentId, StatutAffectation.ACTIVE);

        if (activeOpt.isEmpty()) {
            return AgentTravailDto.builder()
                    .affectationActive(false)
                    .agent(agentSummary)
                    .collegues(List.of())
                    .build();
        }

        AffectationAgentPosteEntity affectation = activeOpt.get();
        PosteEntity poste = affectation.getPoste();
        UniteStructurelleEntity unite = poste != null ? poste.getUniteStructurelle() : null;

        // Mettre à jour le libellé du poste dans le résumé de l'agent
        String posteLibelle = poste != null ? poste.getLibelleDuPoste() : null;
        agentSummary.setPosteLibelle(posteLibelle);

        // Supérieur hiérarchique : responsable courant de l'unité, hors lui-même
        AgentTravailDto.AgentSummary superieurSummary = null;
        if (unite != null) {
            superieurSummary = responsableUniteRepository.findCurrentByUniteId(unite.getId())
                    .map(ResponsableUniteEntity::getAgent)
                    .filter(sup -> !sup.getId().equals(agentId))
                    .map(sup -> toSummary(sup, findPosteLibelle(sup.getId())))
                    .orElse(null);
        }

        // Collègues : agents avec affectation active dans la même unité, hors lui-même
        List<AgentTravailDto.AgentSummary> collegues = new ArrayList<>();
        if (unite != null) {
            for (Agent colleague : agentRepository.findAgentsByUniteId(unite.getId())) {
                if (colleague.getId().equals(agentId)) continue;
                if (superieurSummary != null && colleague.getId().equals(superieurSummary.getId())) continue;
                collegues.add(toSummary(colleague, findPosteLibelle(colleague.getId())));
            }
        }

        return AgentTravailDto.builder()
                .affectationActive(true)
                .posteId(poste != null ? poste.getId() : null)
                .posteLibelle(posteLibelle)
                .posteCodeCourt(poste != null ? poste.getCodeCourt() : null)
                .uniteId(unite != null ? unite.getId() : null)
                .uniteLibelle(unite != null ? unite.getLibelle() : null)
                .uniteType(unite != null && unite.getType() != null ? unite.getType().name() : null)
                .dateDebutAffectation(affectation.getDateDebut())
                .superieur(superieurSummary)
                .agent(agentSummary)
                .collegues(collegues)
                .build();
    }

    private AgentTravailDto.AgentSummary toSummary(Agent a, String posteLibelle) {
        return AgentTravailDto.AgentSummary.builder()
                .id(a.getId())
                .nom(a.getNom())
                .prenom(a.getPrenom())
                .matricule(a.getMatricule())
                .posteLibelle(posteLibelle)
                .build();
    }

    private String findPosteLibelle(Long agentId) {
        return affectationRepository.findByAgentIdAndStatut(agentId, StatutAffectation.ACTIVE)
                .map(AffectationAgentPosteEntity::getPoste)
                .map(PosteEntity::getLibelleDuPoste)
                .orElse(null);
    }
}
