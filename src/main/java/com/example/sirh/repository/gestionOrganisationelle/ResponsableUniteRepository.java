package com.example.sirh.repository.gestionOrganisationelle;

import com.example.sirh.entity.gestionOrganisationelle.ResponsableUniteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResponsableUniteRepository extends JpaRepository<ResponsableUniteEntity, Long>,
        JpaSpecificationExecutor<ResponsableUniteEntity> {

    List<ResponsableUniteEntity> findByAgentId(Long agentId);

    void deleteAllByAgentId(Long agentId);

    /**
     * Renvoie le responsable courant d'une unité à la date donnée : dateDebut ≤ date
     * et dateFin null (mandat ouvert) ou postérieure à la date. Trié par dateDebut
     * décroissante pour ne prendre que le mandat le plus récent en cas de doublon.
     */
    @Query("""
            SELECT r FROM ResponsableUniteEntity r
            WHERE r.unite.id = :uniteId
              AND (r.dateDebut IS NULL OR r.dateDebut <= :date)
              AND (r.dateFin IS NULL OR r.dateFin >= :date)
            ORDER BY r.dateDebut DESC
            """)
    List<ResponsableUniteEntity> findCurrentByUniteId(
            @Param("uniteId") Long uniteId,
            @Param("date") LocalDate date);

    default Optional<ResponsableUniteEntity> findCurrentByUniteId(Long uniteId) {
        return findCurrentByUniteId(uniteId, LocalDate.now()).stream().findFirst();
    }

    @Query("""
            SELECT COUNT(r) > 0 FROM ResponsableUniteEntity r
            WHERE r.agent.id = :agentId
              AND (r.dateDebut IS NULL OR r.dateDebut <= :date)
              AND (r.dateFin IS NULL OR r.dateFin >= :date)
            """)
    boolean existsCurrentByAgentId(
            @Param("agentId") Long agentId,
            @Param("date") LocalDate date);

    default boolean existsCurrentByAgentId(Long agentId) {
        return existsCurrentByAgentId(agentId, LocalDate.now());
    }
}
