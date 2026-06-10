package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AffectationAgentPosteRepository
        extends JpaRepository<AffectationAgentPosteEntity, Long>,
                JpaSpecificationExecutor<AffectationAgentPosteEntity> {

    Optional<AffectationAgentPosteEntity> findByAgentIdAndStatut(Long agentId, StatutAffectation statut);

    Optional<AffectationAgentPosteEntity> findByPosteIdAndStatut(Long posteId, StatutAffectation statut);

    Optional<AffectationAgentPosteEntity> findByAgentIdAndPosteIdAndStatut(Long agentId, Long posteId, StatutAffectation statut);

    /** Vrai s'il existe au moins une affectation dans un statut donné pour un poste rattaché à l'unité. */
    boolean existsByPoste_UniteStructurelle_IdAndStatut(Long uniteId, StatutAffectation statut);

    List<AffectationAgentPosteEntity> findByAgentIdOrderByDateDebutDesc(Long agentId);

    List<AffectationAgentPosteEntity> findByPosteIdOrderByDateDebutDesc(Long posteId);

    // --- Date overlap detection ---

    /**
     * Finds affectations for the same agent whose date range overlaps [dateDebut, dateFin].
     * An open-ended affectation (dateFin IS NULL) is treated as extending to infinity.
     * Excludes a specific affectation id (for update scenarios).
     */
    @Query("""
            SELECT a FROM AffectationAgentPosteEntity a
            WHERE a.agent.id = :agentId
              AND a.id <> :excludeId
              AND a.dateDebut <= :dateFin
              AND (a.dateFin IS NULL OR a.dateFin >= :dateDebut)
            """)
    List<AffectationAgentPosteEntity> findOverlappingByAgent(
            @Param("agentId") Long agentId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("excludeId") Long excludeId);

    /**
     * Same as above, but for open-ended new affectations (dateFin is null → extends to infinity).
     */
    @Query("""
            SELECT a FROM AffectationAgentPosteEntity a
            WHERE a.agent.id = :agentId
              AND a.id <> :excludeId
              AND (a.dateFin IS NULL OR a.dateFin >= :dateDebut)
            """)
    List<AffectationAgentPosteEntity> findOverlappingByAgentOpenEnded(
            @Param("agentId") Long agentId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("excludeId") Long excludeId);

    @Query("""
            SELECT a FROM AffectationAgentPosteEntity a
            WHERE a.poste.id = :posteId
              AND a.id <> :excludeId
              AND a.dateDebut <= :dateFin
              AND (a.dateFin IS NULL OR a.dateFin >= :dateDebut)
            """)
    List<AffectationAgentPosteEntity> findOverlappingByPoste(
            @Param("posteId") Long posteId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("excludeId") Long excludeId);

    @Query("""
            SELECT a FROM AffectationAgentPosteEntity a
            WHERE a.poste.id = :posteId
              AND a.id <> :excludeId
              AND (a.dateFin IS NULL OR a.dateFin >= :dateDebut)
            """)
    List<AffectationAgentPosteEntity> findOverlappingByPosteOpenEnded(
            @Param("posteId") Long posteId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("excludeId") Long excludeId);

    // --- Membership check (used by ResponsableUnite validation) ---

    @Query("""
            SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
            FROM AffectationAgentPosteEntity a
            WHERE a.agent.id = :agentId
              AND a.poste.uniteStructurelle.id = :uniteId
              AND a.statut = 'ACTIVE'
            """)
    boolean existsActiveAffectationForAgentInUnite(
            @Param("agentId") Long agentId,
            @Param("uniteId") Long uniteId);

    // --- Scope resolution for RESPONSABLE_UNITE (single-query, no in-memory scan) ---

    /**
     * Returns the IDs of agents who currently hold an ACTIVE affectation in any
     * structural unit managed by the given responsible agent at the given date.
     * <p>
     * Implemented as a single SQL round-trip with a correlated subquery on the
     * responsible's mandates. Replaces the previous in-memory scan that loaded
     * the entire {@code affectations} table.
     */
    @Query("""
            SELECT DISTINCT a.agent.id FROM AffectationAgentPosteEntity a
            WHERE a.statut = 'ACTIVE'
              AND a.poste.uniteStructurelle.id IN (
                SELECT r.unite.id FROM ResponsableUniteEntity r
                WHERE r.agent.id = :responsibleAgentId
                  AND (r.dateDebut IS NULL OR r.dateDebut <= :date)
                  AND (r.dateFin IS NULL OR r.dateFin >= :date)
              )
            """)
    List<Long> findActiveAgentIdsInUnitsManagedBy(
            @Param("responsibleAgentId") Long responsibleAgentId,
            @Param("date") LocalDate date);

    /**
     * Same as {@link #findActiveAgentIdsInUnitsManagedBy} but projects the agent
     * matricule. Used when scope checks are matricule-based.
     */
    @Query("""
            SELECT DISTINCT a.agent.matricule FROM AffectationAgentPosteEntity a
            WHERE a.statut = 'ACTIVE'
              AND a.poste.uniteStructurelle.id IN (
                SELECT r.unite.id FROM ResponsableUniteEntity r
                WHERE r.agent.id = :responsibleAgentId
                  AND (r.dateDebut IS NULL OR r.dateDebut <= :date)
                  AND (r.dateFin IS NULL OR r.dateFin >= :date)
              )
            """)
    List<String> findActiveMatriculesInUnitsManagedBy(
            @Param("responsibleAgentId") Long responsibleAgentId,
            @Param("date") LocalDate date);

    boolean existsByPosteId(Long posteId);

    long countByStatut(StatutAffectation statut);

    /**
     * Counts active (non-archived) postes that currently have no ACTIVE affectation.
     * Used by the audit center "Postes libérés" KPI.
     */
    @Query("""
            SELECT COUNT(p) FROM PosteEntity p
            WHERE p.dateArchive IS NULL
              AND NOT EXISTS (
                SELECT 1 FROM AffectationAgentPosteEntity a
                WHERE a.poste.id = p.id
                  AND a.statut = 'ACTIVE'
              )
            """)
    long countPostesWithoutActiveAffectation();

    List<AffectationAgentPosteEntity> findAllByStatutAndDateFinBefore(StatutAffectation statut, LocalDate date);

    boolean existsByAgentIdAndStatut(Long agentId, StatutAffectation statut);

    void deleteAllByAgentId(Long agentId);
}
