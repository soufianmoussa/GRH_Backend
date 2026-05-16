package com.example.sirh.repository.Diplome;

import com.example.sirh.entity.Diplome.TypeEtablissementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface TypeEtablissementRepository extends JpaRepository<TypeEtablissementEntity, Long>, JpaSpecificationExecutor<TypeEtablissementEntity> {
}
