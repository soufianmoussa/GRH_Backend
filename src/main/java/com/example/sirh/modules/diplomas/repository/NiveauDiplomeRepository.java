package com.example.sirh.modules.diplomas.repository;

import com.example.sirh.modules.diplomas.entity.NiveauDiplomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface NiveauDiplomeRepository extends JpaRepository<NiveauDiplomeEntity, Long>, JpaSpecificationExecutor<NiveauDiplomeEntity> {
}
