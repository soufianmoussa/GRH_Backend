package com.example.sirh.modules.finance.repository;

import com.example.sirh.modules.finance.entity.CaisseRetraite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


@Repository
public interface CaisseRetraiteRepository extends JpaRepository<CaisseRetraite, Long> , JpaSpecificationExecutor<CaisseRetraite> {

    boolean existsByMatricule(String matricule);
}
