package com.example.sirh.repository.gestionDesMaternite;


import com.example.sirh.entity.gestionDesMaternite.CongeMaternite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CongeMaterniteRepository
        extends JpaRepository<CongeMaternite, Long>,
        JpaSpecificationExecutor<CongeMaternite> {
}

