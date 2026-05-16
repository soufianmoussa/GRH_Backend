package com.example.sirh.repository.indemnites;

import com.example.sirh.entity.indemnites.IndemniteComplementaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface IndemniteComplementaireRepository extends JpaRepository<IndemniteComplementaire, Long>,
        JpaSpecificationExecutor<IndemniteComplementaire> {
}