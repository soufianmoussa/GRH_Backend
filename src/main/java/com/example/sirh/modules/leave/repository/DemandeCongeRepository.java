package com.example.sirh.modules.leave.repository;

import com.example.sirh.modules.leave.entity.DemandeCongeEntity;
import com.example.sirh.modules.leave.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface DemandeCongeRepository extends JpaRepository<DemandeCongeEntity, Long>,
        JpaSpecificationExecutor<DemandeCongeEntity> {

    List<DemandeCongeEntity> findByAgentId(Long agentId);

    List<DemandeCongeEntity> findByAgentIdAndType(Long agentId, String type);

    /** Un type de conge reference par au moins une demande ne peut plus etre supprime. */
    boolean existsByType(String type);

    List<DemandeCongeEntity> findByAgentIdAndStatut(Long agentId, LeaveStatus statut);

    List<DemandeCongeEntity> findByAgentIdIn(java.util.Collection<Long> agentIds);

    void deleteAllByAgentId(Long agentId);

    /**
     * Sums the approved leave days for a given agent, year, and leave type.
     * Useful for calculating consumed leave balance.
     */
    @Query("""
            SELECT COALESCE(SUM(d.duree), 0)
            FROM DemandeCongeEntity d
            WHERE d.agent.id = :agentId
              AND d.type = :type
              AND d.statut = 'APPROUVEE'
              AND EXTRACT(YEAR FROM d.dateDebut) = :annee
            """)
    Integer sumApprovedDaysByAgentAndTypeAndYear(
            @Param("agentId") Long agentId,
            @Param("type") String type,
            @Param("annee") int annee
    );

    /**
     * Sums the pending (EN_ATTENTE) leave days for a given agent, year, and leave type.
     * Used to reserve balance while a request awaits approval.
     */
    @Query("""
            SELECT COALESCE(SUM(d.duree), 0)
            FROM DemandeCongeEntity d
            WHERE d.agent.id = :agentId
              AND d.type = :type
              AND d.statut = 'EN_ATTENTE'
              AND EXTRACT(YEAR FROM d.dateDebut) = :annee
            """)
    Integer sumPendingDaysByAgentAndTypeAndYear(
            @Param("agentId") Long agentId,
            @Param("type") String type,
            @Param("annee") int annee
    );

    /**
     * Same as above but excludes a specific request (used when updating an existing request
     * so the request's own duration is not double-counted).
     */
    @Query("""
            SELECT COALESCE(SUM(d.duree), 0)
            FROM DemandeCongeEntity d
            WHERE d.agent.id = :agentId
              AND d.type = :type
              AND d.statut = 'EN_ATTENTE'
              AND EXTRACT(YEAR FROM d.dateDebut) = :annee
              AND d.id <> :excludeId
            """)
    Integer sumPendingDaysByAgentAndTypeAndYearExcluding(
            @Param("agentId") Long agentId,
            @Param("type") String type,
            @Param("annee") int annee,
            @Param("excludeId") Long excludeId
    );

    /**
     * Returns {@code true} if the given agent already has at least one leave
     * request whose date range intersects {@code [dateDebut, dateFin]} and
     * whose status is one of {@code activeStatuses}.
     * <p>
     * Canonical inclusive interval-overlap predicate:
     * {@code newStart <= existingEnd AND newEnd >= existingStart}.
     * <p>
     * Pass {@code excludeId = -1L} (or any non-existing id) to ignore none.
     * On update, pass the id being updated so a request never overlaps itself.
     * <p>
     * Index recommendation:
     * {@code (agent_id, statut, date_debut, date_fin)} on {@code demandes_conges}.
     */
    @Query("""
            SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END
            FROM DemandeCongeEntity d
            WHERE d.agent.id = :agentId
              AND d.id <> :excludeId
              AND d.statut IN :activeStatuses
              AND d.dateDebut <= :dateFin
              AND d.dateFin   >= :dateDebut
            """)
    boolean existsOverlapping(
            @Param("agentId") Long agentId,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("activeStatuses") Collection<LeaveStatus> activeStatuses,
            @Param("excludeId") Long excludeId
    );
}
