package com.example.sirh.repository.famille_professionnelle;

import com.example.sirh.entity.famille_professionnelle.FamilleProfessionnelleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilleProfessionnelleRepository extends JpaRepository<FamilleProfessionnelleEntity, Long>,
        JpaSpecificationExecutor<FamilleProfessionnelleEntity> {

    boolean existsByFamilleIgnoreCase(String famille);
}
