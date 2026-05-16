package com.example.sirh.repository.Echelon;

import com.example.sirh.entity.Echelon.EchelonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EchelonRepository extends JpaRepository<EchelonEntity, Long>, JpaSpecificationExecutor<EchelonEntity> {

}
