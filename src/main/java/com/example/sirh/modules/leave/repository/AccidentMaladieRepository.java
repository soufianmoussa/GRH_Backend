package com.example.sirh.modules.leave.repository;

import com.example.sirh.modules.leave.entity.AccidentMaladie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AccidentMaladieRepository extends JpaRepository<AccidentMaladie, Long>, JpaSpecificationExecutor<AccidentMaladie> {
}
