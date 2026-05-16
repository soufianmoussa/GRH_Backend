package com.example.sirh.repository.PretsFinanciers;


import com.example.sirh.entity.PretsFinanciers.PretFinancierEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PretFinancierRepository extends JpaRepository<PretFinancierEntity, Long>,
        JpaSpecificationExecutor<PretFinancierEntity> {
}
