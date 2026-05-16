package com.example.sirh.modules.finance.repository;


import com.example.sirh.modules.finance.entity.PretFinancierEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PretFinancierRepository extends JpaRepository<PretFinancierEntity, Long>,
        JpaSpecificationExecutor<PretFinancierEntity> {
}
