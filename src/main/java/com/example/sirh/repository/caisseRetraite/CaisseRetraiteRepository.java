package com.example.sirh.repository.caisseRetraite;

import com.example.sirh.entity.caisseRetraite.CaisseRetraite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


@Repository
public interface CaisseRetraiteRepository extends JpaRepository<CaisseRetraite, Long> , JpaSpecificationExecutor<CaisseRetraite> {

    boolean existsByMatricule(String matricule);
}
