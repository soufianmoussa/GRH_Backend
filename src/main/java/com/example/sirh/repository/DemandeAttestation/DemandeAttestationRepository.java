package com.example.sirh.repository.DemandeAttestation;

import com.example.sirh.entity.DemandeAttestation.DemandeAttestationEntity;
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
