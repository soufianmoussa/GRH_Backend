package com.example.sirh.repository.MesCompetences;

import com.example.sirh.entity.MesCompetences.MesCompetencesEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface MesCompetencesRepository extends JpaRepository<MesCompetencesEntity, Long>,
        JpaSpecificationExecutor<MesCompetencesEntity> {

    Page<MesCompetencesEntity> findByMatricule(String matricule, Pageable pageable);

    Page<MesCompetencesEntity> findByMatriculeIn(Collection<String> matricules, Pageable pageable);
}
