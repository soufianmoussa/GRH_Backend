package com.example.sirh.repository.Diplome;

import com.example.sirh.entity.Diplome.NiveauDiplomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface NiveauDiplomeRepository extends JpaRepository<NiveauDiplomeEntity, Long>, JpaSpecificationExecutor<NiveauDiplomeEntity> {
}
