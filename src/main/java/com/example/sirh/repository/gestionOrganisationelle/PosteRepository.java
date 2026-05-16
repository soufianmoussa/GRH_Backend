package com.example.sirh.repository.gestionOrganisationelle;

import com.example.sirh.entity.gestionOrganisationelle.PosteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PosteRepository extends JpaRepository<PosteEntity, Long>,
        JpaSpecificationExecutor<PosteEntity> {

    boolean existsByCodeCourt(String codeCourt);
    boolean existsByCodeCourtAndIdNot(String codeCourt, Long id);

    @Query("""
            SELECT p FROM PosteEntity p
            WHERE p.id NOT IN (
                SELECT aap.poste.id FROM AffectationAgentPosteEntity aap
                WHERE aap.statut = com.example.sirh.enums.StatutAffectation.ACTIVE
            )
            ORDER BY p.libelleDuPoste
            """)
    List<PosteEntity> findPostesWithoutActiveAffectation();
}