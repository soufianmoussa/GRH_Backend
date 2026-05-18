package com.example.sirh.modules.leave.repository;


import com.example.sirh.modules.leave.entity.CongeMaternite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CongeMaterniteRepository
        extends JpaRepository<CongeMaternite, Long>,
        JpaSpecificationExecutor<CongeMaternite> {
}

