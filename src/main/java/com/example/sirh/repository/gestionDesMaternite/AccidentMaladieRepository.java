package com.example.sirh.repository.gestionDesMaternite;

import com.example.sirh.entity.gestionDesMaternite.AccidentMaladie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AccidentMaladieRepository extends JpaRepository<AccidentMaladie, Long>, JpaSpecificationExecutor<AccidentMaladie> {
}
