package com.example.sirh.repository.gestionOrganisationelle;

import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UniteStructurelleRepository extends JpaRepository<UniteStructurelleEntity, Long>,
        JpaSpecificationExecutor<UniteStructurelleEntity> {

    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
}