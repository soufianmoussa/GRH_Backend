package com.example.sirh.modules.career.repository;


import com.example.sirh.modules.career.entity.EchelleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EchelleRepository extends JpaRepository<EchelleEntity, Long>, JpaSpecificationExecutor<EchelleEntity> {
}
