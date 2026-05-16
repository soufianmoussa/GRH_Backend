package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.DemandeAttestationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;

public interface DemandeAttestationRepository extends JpaRepository<DemandeAttestationEntity, Long>,
        JpaSpecificationExecutor<DemandeAttestationEntity> {

    Page<DemandeAttestationEntity> findByMatricule(String matricule, Pageable pageable);

    Page<DemandeAttestationEntity> findByMatriculeIn(Collection<String> matricules, Pageable pageable);
}
