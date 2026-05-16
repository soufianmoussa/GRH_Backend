package com.example.sirh.repository.SituationActuelle;

import com.example.sirh.entity.SituationActuelle.SituationActuelleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface SituationActuelleRepository extends JpaRepository<SituationActuelleEntity, Long>,
        JpaSpecificationExecutor<SituationActuelleEntity> {

    Page<SituationActuelleEntity> findByMatricule(String matricule, Pageable pageable);

    Page<SituationActuelleEntity> findByMatriculeIn(Collection<String> matricules, Pageable pageable);
}
