package com.example.sirh.modules.payroll.repository;


import com.example.sirh.modules.payroll.entity.IndemnitePermanente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface IndemnitePermanenteRepository extends JpaRepository<IndemnitePermanente, Long>,
        JpaSpecificationExecutor<IndemnitePermanente> {
}