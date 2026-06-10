package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.entity.HistoriqueAffectationEntity;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.modules.organization.enums.MouvementType;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.organization.repository.HistoriqueAffectationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Generates historique rows automatically when an affectation is created,
 * transferred, or closed. Called from AffectationAgentPosteServiceImpl.
 *
 * Each row records the explicit movement type, the resulting status, FKs to
 * agent / poste / unite (before and after), the actor who performed the action
 * (Spring Security principal, falls back to "system"), and the motif when
 * available — alongside legacy text snapshots kept for back-compat.
 */
@Service
@RequiredArgsConstructor
public class HistoriqueAffectationGenerator {

    private static final String SYSTEM_ACTOR = "system";

    private final HistoriqueAffectationRepository historiqueRepository;

    public void recordCreation(AffectationAgentPosteEntity affectation) {
        recordCreation(affectation, affectation.getMotif());
    }

    public void recordCreation(AffectationAgentPosteEntity affectation, String motif) {
        Agent agent = affectation.getAgent();
        PosteEntity poste = affectation.getPoste();
        UniteStructurelleEntity unite = poste != null ? poste.getUniteStructurelle() : null;

        HistoriqueAffectationEntity historique = baseRow(agent)
                .type(MouvementType.CREATION)
                .statut(StatutAffectation.ACTIVE)
                .dateEffet(affectation.getDateDebut())
                .nouveauPoste(poste)
                .nouvelleUnite(unite)
                .nouvelleImpBudg(poste != null ? poste.getCodeCourt() : null)
                .nouvelleLocalite(buildLocalite(affectation))
                .motif(motif)
                .performedBy(currentActor())
                .build();

        historiqueRepository.save(historique);
    }

    public void recordClosure(AffectationAgentPosteEntity affectation) {
        recordClosure(affectation, affectation.getMotif());
    }

    public void recordClosure(AffectationAgentPosteEntity affectation, String motif) {
        Agent agent = affectation.getAgent();
        PosteEntity poste = affectation.getPoste();
        UniteStructurelleEntity unite = poste != null ? poste.getUniteStructurelle() : null;

        HistoriqueAffectationEntity historique = baseRow(agent)
                .type(MouvementType.CLOTURE)
                .statut(StatutAffectation.CLOTUREE)
                .dateEffet(affectation.getDateFin() != null ? affectation.getDateFin() : LocalDate.now())
                .ancienPoste(poste)
                .ancienneUnite(unite)
                .ancienneImpBudg(poste != null ? poste.getCodeCourt() : null)
                .ancienneLocalite(buildLocalite(affectation))
                .motif(motif)
                .performedBy(currentActor())
                .build();

        historiqueRepository.save(historique);
    }

    public void recordTransfer(AffectationAgentPosteEntity oldAffectation,
                               AffectationAgentPosteEntity newAffectation) {
        recordTransfer(oldAffectation, newAffectation, newAffectation.getMotif());
    }

    public void recordTransfer(AffectationAgentPosteEntity oldAffectation,
                               AffectationAgentPosteEntity newAffectation,
                               String motif) {
        Agent agent = oldAffectation.getAgent();
        PosteEntity oldPoste = oldAffectation.getPoste();
        PosteEntity newPoste = newAffectation.getPoste();
        UniteStructurelleEntity oldUnite = oldPoste != null ? oldPoste.getUniteStructurelle() : null;
        UniteStructurelleEntity newUnite = newPoste != null ? newPoste.getUniteStructurelle() : null;

        HistoriqueAffectationEntity historique = baseRow(agent)
                .type(MouvementType.TRANSFERT)
                .statut(StatutAffectation.ACTIVE)
                .dateEffet(newAffectation.getDateDebut())
                .ancienPoste(oldPoste)
                .ancienneUnite(oldUnite)
                .ancienneImpBudg(oldPoste != null ? oldPoste.getCodeCourt() : null)
                .ancienneLocalite(buildLocalite(oldAffectation))
                .nouveauPoste(newPoste)
                .nouvelleUnite(newUnite)
                .nouvelleImpBudg(newPoste != null ? newPoste.getCodeCourt() : null)
                .nouvelleLocalite(buildLocalite(newAffectation))
                .motif(motif)
                .performedBy(currentActor())
                .build();

        historiqueRepository.save(historique);
    }

    // -------------------------------------------------------------------------
    // helpers
    // -------------------------------------------------------------------------

    private HistoriqueAffectationEntity.HistoriqueAffectationEntityBuilder baseRow(Agent agent) {
        return HistoriqueAffectationEntity.builder()
                .agent(agent)
                .matricule(agent != null ? agent.getMatricule() : null)
                .agentNomSnapshot(agent != null ? agent.getNom() : null)
                .agentPrenomSnapshot(agent != null ? agent.getPrenom() : null);
    }

    private String buildLocalite(AffectationAgentPosteEntity affectation) {
        if (affectation == null || affectation.getPoste() == null) return null;
        String posteLabel = affectation.getPoste().getLibelleDuPoste();
        UniteStructurelleEntity unite = affectation.getPoste().getUniteStructurelle();
        if (unite != null) {
            return posteLabel + " — " + unite.getLibelle();
        }
        return posteLabel;
    }

    private String currentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return SYSTEM_ACTOR;
        }
        String name = auth.getName();
        return (name == null || name.isBlank() || "anonymousUser".equals(name)) ? SYSTEM_ACTOR : name;
    }
}
