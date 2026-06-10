package com.example.sirh.modules.agent.service.impl;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.agent.dto.AdresseDto;
import com.example.sirh.modules.agent.dto.AgentCreateRequest;
import com.example.sirh.modules.agent.dto.AgentFullDto;
import com.example.sirh.modules.agent.dto.EnfantDto;
import com.example.sirh.modules.agent.enums.AgentStatus;
import com.example.sirh.modules.career.entity.EchelleEntity;
import com.example.sirh.modules.career.entity.EchelonEntity;
import com.example.sirh.modules.career.entity.GradeEntity;
import com.example.sirh.modules.career.mapper.EchelleMapper;
import com.example.sirh.modules.career.mapper.EchelonMapper;
import com.example.sirh.modules.career.mapper.GradeMapper;
import com.example.sirh.modules.career.repository.EchelleRepository;
import com.example.sirh.modules.career.repository.EchelonRepository;
import com.example.sirh.modules.career.repository.GradeRepository;
import com.example.sirh.modules.agent.entity.MatriculeEntity;
import com.example.sirh.modules.agent.entity.*;
import com.example.sirh.modules.agent.enums.MatriculeStatus;
import com.example.sirh.modules.agent.enums.SituationFamiliale;
import com.example.sirh.modules.agent.enums.TypeAdresse;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.mapper.MatriculeMapper;
import com.example.sirh.modules.agent.mapper.AgentSubEntitiesMapper;
import com.example.sirh.modules.agent.repository.MatriculeRepository;
import com.example.sirh.modules.agent.repository.*;
import com.example.sirh.modules.agent.service.AgentCreationService;
import com.example.sirh.modules.leave.service.SoldeCongeInitializationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Orchestrateur du workflow de création/édition complète d'un agent (wizard RH).
 *
 * Responsabilités :
 *  - valider que le matricule cible est DISPONIBLE (création) ou cohérent (update)
 *  - persister Agent + ses 5 sous-entités dans une seule transaction
 *  - basculer le statut du matricule sur AFFECTE
 *  - initialiser le solde de congé (best-effort)
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AgentCreationServiceImpl implements AgentCreationService {

    private final AgentRepository agentRepository;
    private final MatriculeRepository matriculeRepository;
    private final AdresseRepository adresseRepository;
    private final CoordonneesBancairesRepository coordonneesBancairesRepository;
    private final CoordonneesProfessionnellesRepository coordonneesProfessionnellesRepository;
    private final ConjointRepository conjointRepository;
    private final EnfantRepository enfantRepository;

    private final AgentSubEntitiesMapper subMapper;
    private final MatriculeMapper matriculeMapper;
    private final GradeMapper gradeMapper;
    private final EchelleMapper echelleMapper;
    private final EchelonMapper echelonMapper;

    private final GradeRepository gradeRepository;
    private final EchelleRepository echelleRepository;
    private final EchelonRepository echelonRepository;

    private final SoldeCongeInitializationService soldeInitializationService;
    private final ISecurityScopeService scopeService;

    // =========================================================================
    // CREATE
    // =========================================================================
    @Override
    public AgentFullDto createFull(AgentCreateRequest req) {
        MatriculeEntity matricule;
        if (req.getMatriculeId() != null) {
            matricule = matriculeRepository.findById(req.getMatriculeId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Matricule introuvable id=" + req.getMatriculeId()));

            if (matricule.getStatus() != MatriculeStatus.DISPONIBLE) {
                throw new BadRequestException(
                        "Le matricule " + matricule.getMatricule() + " n'est pas disponible (statut="
                                + matricule.getStatus() + ")");
            }
        } else {
            matricule = createMatriculeFromRequest(req);
        }

        if (agentRepository.existsByMatricule(matricule.getMatricule())) {
            throw new BadRequestException("Un agent existe déjà avec ce matricule");
        }
        if (req.getCin() != null && agentRepository.existsByCin(req.getCin())) {
            throw new BadRequestException("Ce CIN existe déjà");
        }

        validateConjointRule(req.getSituation(), req);

        Agent agent = buildAgentFromRequest(new Agent(), matricule, req);
        agent.setStatus(AgentStatus.INCOMPLETE);
        Agent saved = agentRepository.save(agent);

        persistSubEntities(saved, req, false);

        // Dirty-checking flushera le changement de statut au commit : pas de save() explicite.
        matricule.setStatus(MatriculeStatus.AFFECTE);

        // Best-effort : un échec d'init solde ne doit pas rollback la création d'agent.
        try {
            soldeInitializationService.initializeForAgent(saved.getId(), null, false);
        } catch (Exception ex) {
            log.error("Echec init solde congé pour agent id={}: {}", saved.getId(), ex.getMessage(), ex);
        }

        return buildFullDto(saved, matricule);
    }

    // =========================================================================
    // UPDATE
    // =========================================================================
    @Override
    public AgentFullDto updateFull(Long agentId, AgentCreateRequest req) {
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable id=" + agentId));

        scopeService.requireOwnershipByAgentId(agentId);

        MatriculeEntity matricule = matriculeRepository.findByMatricule(agent.getMatricule())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Matricule introuvable : " + agent.getMatricule()));

        if (req.getMatriculeId() != null && !req.getMatriculeId().equals(matricule.getId())) {
            throw new BadRequestException(
                    "Le matricule lié à un agent ne peut pas être changé après création");
        }

        if (req.getCin() != null && !req.getCin().equals(agent.getCin())
                && agentRepository.existsByCin(req.getCin())) {
            throw new BadRequestException("Ce CIN existe déjà");
        }

        // NB : pas de validateConjointRule ici. Cette mise à jour porte le parcours d'onboarding
        // qui enregistre les informations de façon incrémentale (la situation familiale est choisie
        // à l'étape « Identité », le conjoint à l'étape « Coordonnées »). Exiger le conjoint dès la
        // sauvegarde bloquerait l'agent (et imposait au frontend de différer l'envoi de situation=M).
        // La complétude « marié(e) ⇒ conjoint » est désormais contrôlée à la SOUMISSION du dossier
        // (OnboardingServiceImpl.submitProcess). La création directe d'un agent garde la règle stricte.

        applyMatriculeEditableFields(matricule, req);

        buildAgentFromRequest(agent, matricule, req);

        persistSubEntities(agent, req, true);

        return buildFullDto(agent, matricule);
    }

    // =========================================================================
    // READ
    // =========================================================================
    @Override
    @Transactional(readOnly = true)
    public AgentFullDto findFullById(Long agentId) {
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable id=" + agentId));
        scopeService.requireOwnershipByAgentId(agentId);

        MatriculeEntity matricule = matriculeRepository.findByMatricule(agent.getMatricule())
                .orElse(null);

        return buildFullDto(agent, matricule);
    }

    // =========================================================================
    // Helpers privés
    // =========================================================================
    private Agent buildAgentFromRequest(Agent agent, MatriculeEntity matricule, AgentCreateRequest req) {
        agent.setMatricule(matricule.getMatricule());
        agent.setNom(req.getNom());
        agent.setPrenom(req.getPrenom());
        agent.setCin(req.getCin());
        agent.setSexe(req.getSexe());
        agent.setDateNaissance(req.getDateNaissance());
        agent.setNomTuteurAr(req.getNomTuteurAr());
        agent.setPrenomTuteurAr(req.getPrenomTuteurAr());
        agent.setPprTuteur(req.getPprTuteur());
        agent.setDateTutorat(req.getDateTutorat());
        agent.setNumEnfant(req.getNumEnfant());
        agent.setSituation(req.getSituation());
        applyClassification(agent, req);
        return agent;
    }

    private void applyClassification(Agent agent, AgentCreateRequest req) {
        if (req.getGradeId() != null) {
            GradeEntity grade = gradeRepository.findById(req.getGradeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Grade introuvable id=" + req.getGradeId()));
            agent.setGrade(grade);
        }
        if (req.getEchelleId() != null) {
            EchelleEntity echelle = echelleRepository.findById(req.getEchelleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Echelle introuvable id=" + req.getEchelleId()));
            agent.setEchelle(echelle);
        }
        if (req.getEchelonId() != null) {
            EchelonEntity echelon = echelonRepository.findById(req.getEchelonId())
                    .orElseThrow(() -> new ResourceNotFoundException("Echelon introuvable id=" + req.getEchelonId()));
            agent.setEchelon(echelon);
        }
    }

    private void persistSubEntities(Agent agent, AgentCreateRequest req, boolean upsert) {
        // Adresses (1-N) — sync par id : update existantes, insère nouvelles, supprime manquantes.
        syncAdresses(agent, req.getAdresses(), upsert);

        // Coordonnées bancaires
        if (req.getCoordonneesBancaires() != null) {
            CoordonneesBancaires cb = upsert
                    ? coordonneesBancairesRepository.findByAgent_Id(agent.getId()).orElseGet(CoordonneesBancaires::new)
                    : new CoordonneesBancaires();
            subMapper.update(req.getCoordonneesBancaires(), cb);
            cb.setAgent(agent);
            coordonneesBancairesRepository.save(cb);
        }

        // Coordonnées pro
        if (req.getCoordonneesProfessionnelles() != null) {
            CoordonneesProfessionnelles cp = upsert
                    ? coordonneesProfessionnellesRepository.findByAgent_Id(agent.getId()).orElseGet(CoordonneesProfessionnelles::new)
                    : new CoordonneesProfessionnelles();
            subMapper.update(req.getCoordonneesProfessionnelles(), cp);
            cp.setAgent(agent);
            coordonneesProfessionnellesRepository.save(cp);
        }

        // Conjoint
        if (req.getConjoint() != null) {
            Conjoint conj = upsert
                    ? conjointRepository.findByAgent_Id(agent.getId()).orElseGet(Conjoint::new)
                    : new Conjoint();
            subMapper.update(req.getConjoint(), conj);
            conj.setAgent(agent);
            conjointRepository.save(conj);
        } else if (upsert) {
            conjointRepository.findByAgent_Id(agent.getId()).ifPresent(conjointRepository::delete);
        }

        // Enfants (replace-all en update pour rester simple)
        if (upsert) {
            enfantRepository.deleteAllByAgent_Id(agent.getId());
        }
        if (req.getEnfants() != null) {
            for (EnfantDto dto : req.getEnfants()) {
                Enfant e = subMapper.toEntity(dto);
                e.setId(null);
                e.setAgent(agent);
                enfantRepository.save(e);
            }
        }
    }

    private AgentFullDto buildFullDto(Agent agent, MatriculeEntity matricule) {
        List<Enfant> enfants = enfantRepository.findAllByAgent_IdOrderByDateNaissanceAsc(agent.getId());
        return AgentFullDto.builder()
                .id(agent.getId())
                .matricule(matricule != null ? matriculeMapper.toDto(matricule) : null)
                .status(agent.getStatus())
                .grade(agent.getGrade() != null ? gradeMapper.toDto(agent.getGrade()) : null)
                .echelle(agent.getEchelle() != null ? echelleMapper.toDto(agent.getEchelle()) : null)
                .echelon(agent.getEchelon() != null ? echelonMapper.toDto(agent.getEchelon()) : null)
                .nom(agent.getNom())
                .prenom(agent.getPrenom())
                .cin(agent.getCin())
                .sexe(agent.getSexe())
                .situation(agent.getSituation())
                .dateNaissance(agent.getDateNaissance())
                .nomTuteurAr(agent.getNomTuteurAr())
                .prenomTuteurAr(agent.getPrenomTuteurAr())
                .pprTuteur(agent.getPprTuteur())
                .dateTutorat(agent.getDateTutorat())
                .numEnfant(agent.getNumEnfant())
                .adresses(subMapper.toAdresseDtos(
                        adresseRepository.findAllByAgent_IdOrderByTypeAscIdAsc(agent.getId())))
                .coordonneesBancaires(coordonneesBancairesRepository.findByAgent_Id(agent.getId())
                        .map(subMapper::toDto).orElse(null))
                .coordonneesProfessionnelles(coordonneesProfessionnellesRepository.findByAgent_Id(agent.getId())
                        .map(subMapper::toDto).orElse(null))
                .conjoint(conjointRepository.findByAgent_Id(agent.getId())
                        .map(subMapper::toDto).orElse(null))
                .enfants(enfants.isEmpty() ? Collections.emptyList() : subMapper.toEnfantDtos(enfants))
                .build();
    }

    /**
     * Synchronise la liste d'adresses d'un agent.
     *  - Les dtos avec id connu mettent à jour l'entité correspondante.
     *  - Les dtos sans id (ou id inconnu) créent une nouvelle entité.
     *  - Les adresses existantes non présentes dans le payload sont supprimées.
     *  - Valide qu'au plus UNE adresse est typée PRINCIPALE (cohérence avec l'index DB).
     */
    private void syncAdresses(Agent agent, List<AdresseDto> dtos, boolean upsert) {
        List<AdresseDto> incoming = dtos != null ? dtos : List.of();

        long principales = incoming.stream()
                .filter(d -> d.getType() == TypeAdresse.PRINCIPALE)
                .count();
        if (principales > 1) {
            throw new BadRequestException("Une seule adresse PRINCIPALE est autorisée par agent");
        }

        List<Adresse> existing = upsert
                ? adresseRepository.findAllByAgent_IdOrderByTypeAscIdAsc(agent.getId())
                : List.of();
        Map<Long, Adresse> byId = new HashMap<>();
        for (Adresse a : existing) byId.put(a.getId(), a);

        // Le wizard agent enregistre son adresse sans renvoyer l'id persisté. Une PRINCIPALE
        // entrante doit donc être réconciliée par type avec la PRINCIPALE existante : sinon on
        // INSÈRE une seconde PRINCIPALE, ce qui viole l'index unique partiel
        // uk_agent_adresse_principale (une seule PRINCIPALE par agent) et remonte en HTTP 409.
        Adresse existingPrincipale = existing.stream()
                .filter(a -> a.getType() == TypeAdresse.PRINCIPALE)
                .findFirst()
                .orElse(null);

        Set<Long> keptIds = new HashSet<>();
        for (AdresseDto dto : incoming) {
            Adresse entity = dto.getId() != null ? byId.get(dto.getId()) : null;
            if (entity == null && dto.getType() == TypeAdresse.PRINCIPALE) {
                entity = existingPrincipale;
            }
            if (entity == null) entity = new Adresse();
            subMapper.update(dto, entity);
            entity.setAgent(agent);
            Adresse saved = adresseRepository.save(entity);
            keptIds.add(saved.getId());
        }

        if (upsert) {
            for (Adresse old : existing) {
                if (!keptIds.contains(old.getId())) {
                    adresseRepository.delete(old);
                }
            }
        }
    }

    private void validateConjointRule(SituationFamiliale situation, AgentCreateRequest req) {
        if (situation == SituationFamiliale.M && req.getConjoint() == null) {
            throw new BadRequestException(
                    "La situation familiale est MARIÉ(E) : les informations du conjoint sont obligatoires");
        }
    }

    /**
     * Crée un matricule à partir des champs de la requête, en vérifiant l'unicité.
     * Utilisé quand la création d'agent initialise le matricule en même temps.
     */
    private MatriculeEntity createMatriculeFromRequest(AgentCreateRequest req) {
        if (req.getMatricule() == null || req.getMatricule().isBlank()) {
            throw new BadRequestException("Le matricule est obligatoire");
        }
        if (req.getDateRecrutement() == null) {
            throw new BadRequestException("La date de recrutement est obligatoire");
        }
        if (matriculeRepository.existsByMatricule(req.getMatricule())) {
            throw new BadRequestException("Ce matricule existe déjà");
        }
        MatriculeEntity m = MatriculeEntity.builder()
                .matricule(req.getMatricule())
                .dateRecrutement(req.getDateRecrutement())
                .domaine(req.getDomaine())
                .sousDomaine(req.getSousDomaine())
                .categorie(req.getCategorie())
                .typeContrat(req.getTypeContrat())
                .status(MatriculeStatus.DISPONIBLE)
                .build();
        return matriculeRepository.save(m);
    }

    /**
     * Met à jour les champs modifiables du matricule associé à l'agent. Le numéro
     * de matricule lui-même reste immuable — seuls dateRecrutement, domaine,
     * sousDomaine, categorie et typeContrat peuvent évoluer après création.
     */
    private void applyMatriculeEditableFields(MatriculeEntity matricule, AgentCreateRequest req) {
        if (req.getDateRecrutement() != null) matricule.setDateRecrutement(req.getDateRecrutement());
        if (req.getDomaine() != null) matricule.setDomaine(req.getDomaine());
        if (req.getSousDomaine() != null) matricule.setSousDomaine(req.getSousDomaine());
        if (req.getCategorie() != null) matricule.setCategorie(req.getCategorie());
        if (req.getTypeContrat() != null) matricule.setTypeContrat(req.getTypeContrat());
    }
}
