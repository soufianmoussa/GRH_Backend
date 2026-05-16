package com.example.sirh.service.historiqueAffectation;

import com.example.sirh.entity.gestionOrganisationelle.AffectationAgentPosteEntity;
import com.example.sirh.entity.historiqueAffectation.HistoriqueAffectationEntity;
import com.example.sirh.repository.historiqueAffectation.HistoriqueAffectationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Generates historique rows automatically when an affectation
 * is created or closed. Called from AffectationAgentPosteServiceImpl.
 *
 * Business rules:
 * - On CREATE: records the new assignment (ancienne = empty, nouvelle = new poste/unite)
 * - On CLOSE:  records the departure  (ancienne = old poste/unite, nouvelle = empty)
 */
@Service
@RequiredArgsConstructor
public class HistoriqueAffectationGenerator {

    private final HistoriqueAffectationRepository historiqueRepository;

    /**
     * Called when a new affectation is created.
     * Records: "agent X was assigned to poste Y in unite Z on dateDebut".
     */
    public void recordCreation(AffectationAgentPosteEntity affectation) {
        String matricule = affectation.getAgent().getMatricule();
        String nouvelleLocalite = buildLocalite(affectation);
        String nouvelleImpBudg = affectation.getPoste().getCodeCourt();

        HistoriqueAffectationEntity historique = HistoriqueAffectationEntity.builder()
                .matricule(matricule)
                .dateEffet(affectation.getDateDebut())
                .ancienneImpBudg(null)
                .ancienneLocalite(null)
                .nouvelleImpBudg(nouvelleImpBudg)
                .nouvelleLocalite(nouvelleLocalite)
                .build();

        historiqueRepository.save(historique);
    }

    /**
     * Called when an affectation is closed.
     * Records: "agent X left poste Y in unite Z on dateFin".
     */
    public void recordClosure(AffectationAgentPosteEntity affectation) {
        String matricule = affectation.getAgent().getMatricule();
        String ancienneLocalite = buildLocalite(affectation);
        String ancienneImpBudg = affectation.getPoste().getCodeCourt();

        HistoriqueAffectationEntity historique = HistoriqueAffectationEntity.builder()
                .matricule(matricule)
                .dateEffet(affectation.getDateFin() != null ? affectation.getDateFin() : LocalDate.now())
                .ancienneImpBudg(ancienneImpBudg)
                .ancienneLocalite(ancienneLocalite)
                .nouvelleImpBudg(null)
                .nouvelleLocalite(null)
                .build();

        historiqueRepository.save(historique);
    }

    /**
     * Called when an agent moves from one affectation to another
     * (close old + create new in a single operation).
     */
    public void recordTransfer(AffectationAgentPosteEntity oldAffectation,
                               AffectationAgentPosteEntity newAffectation) {
        String matricule = oldAffectation.getAgent().getMatricule();

        HistoriqueAffectationEntity historique = HistoriqueAffectationEntity.builder()
                .matricule(matricule)
                .dateEffet(newAffectation.getDateDebut())
                .ancienneImpBudg(oldAffectation.getPoste().getCodeCourt())
                .ancienneLocalite(buildLocalite(oldAffectation))
                .nouvelleImpBudg(newAffectation.getPoste().getCodeCourt())
                .nouvelleLocalite(buildLocalite(newAffectation))
                .build();

        historiqueRepository.save(historique);
    }

    private String buildLocalite(AffectationAgentPosteEntity affectation) {
        String posteLabel = affectation.getPoste().getLibelleDuPoste();
        var unite = affectation.getPoste().getUniteStructurelle();
        if (unite != null) {
            return posteLabel + " — " + unite.getLibelle();
        }
        return posteLabel;
    }
}
