package com.example.sirh.modules.leave.repository;

import com.example.sirh.modules.leave.entity.SoldeCongeEntity;
import com.example.sirh.modules.leave.enums.LeaveType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SoldeCongeRepository extends JpaRepository<SoldeCongeEntity, Long> {

    Optional<SoldeCongeEntity> findByAgentIdAndAnneeAndTypeConge(Long agentId, Integer annee, LeaveType typeConge);

    /**
     * Same lookup but acquires a PESSIMISTIC_WRITE lock on the row,
     * preventing concurrent balance modifications (overbooking).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SoldeCongeEntity s WHERE s.agent.id = :agentId AND s.annee = :annee AND s.typeConge = :typeConge")
    Optional<SoldeCongeEntity> findByAgentIdAndAnneeAndTypeCongeForUpdate(
            @Param("agentId") Long agentId,
            @Param("annee") Integer annee,
            @Param("typeConge") LeaveType typeConge);

    boolean existsByAgentIdAndAnneeAndTypeConge(Long agentId, Integer annee, LeaveType typeConge);

    List<SoldeCongeEntity> findByAgentId(Long agentId);

    List<SoldeCongeEntity> findByAgentIdAndAnnee(Long agentId, Integer annee);

    void deleteAllByAgentId(Long agentId);
}
