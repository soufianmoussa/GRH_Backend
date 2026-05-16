package com.example.sirh.repository.echelle;


import com.example.sirh.entity.echelle.EchelleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EchelleRepository extends JpaRepository<EchelleEntity, Long>, JpaSpecificationExecutor<EchelleEntity> {
}
