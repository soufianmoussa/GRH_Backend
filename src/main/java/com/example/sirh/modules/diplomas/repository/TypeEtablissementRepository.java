package com.example.sirh.modules.diplomas.repository;

import com.example.sirh.modules.diplomas.entity.TypeEtablissementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface TypeEtablissementRepository extends JpaRepository<TypeEtablissementEntity, Long>, JpaSpecificationExecutor<TypeEtablissementEntity> {
}
