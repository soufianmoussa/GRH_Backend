package com.example.sirh.repository.ServiceAnterieur;


import com.example.sirh.entity.ServiceAnterieur.ServiceAnterieurEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceAnterieurRepository extends JpaRepository<ServiceAnterieurEntity, Long>,
        JpaSpecificationExecutor<ServiceAnterieurEntity> {
}
