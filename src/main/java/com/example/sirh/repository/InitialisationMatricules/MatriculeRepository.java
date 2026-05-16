package com.example.sirh.repository.InitialisationMatricules;

import com.example.sirh.entity.InitialisationMatricules.MatriculeEntity;
import com.example.sirh.enums.MatriculeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface MatriculeRepository extends JpaRepository<MatriculeEntity, Long>,
        JpaSpecificationExecutor<MatriculeEntity> {

    Optional<MatriculeEntity> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);

    List<MatriculeEntity> findAllByStatusOrderByDateRecrutementDesc(MatriculeStatus status);
}
