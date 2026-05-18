package com.example.sirh.modules.agent.repository;


import com.example.sirh.modules.agent.entity.ServiceAnterieurEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceAnterieurRepository extends JpaRepository<ServiceAnterieurEntity, Long>,
        JpaSpecificationExecutor<ServiceAnterieurEntity> {
}
