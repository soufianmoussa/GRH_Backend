package com.example.sirh.repository.Diplome;

import com.example.sirh.entity.Diplome.SpecialiteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SpecialiteRepository extends JpaRepository<SpecialiteEntity, Long>, JpaSpecificationExecutor<SpecialiteEntity> {
}
