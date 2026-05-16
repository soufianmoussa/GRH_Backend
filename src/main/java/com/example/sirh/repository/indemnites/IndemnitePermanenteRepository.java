package com.example.sirh.repository.indemnites;


import com.example.sirh.entity.indemnites.IndemnitePermanente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface IndemnitePermanenteRepository extends JpaRepository<IndemnitePermanente, Long>,
        JpaSpecificationExecutor<IndemnitePermanente> {
}