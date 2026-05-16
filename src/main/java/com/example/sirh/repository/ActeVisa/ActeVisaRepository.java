package com.example.sirh.repository.ActeVisa;

import com.example.sirh.entity.ActeVisa.ActeVisaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ActeVisaRepository extends JpaRepository<ActeVisaEntity, Long>,
        JpaSpecificationExecutor<ActeVisaEntity> {
}
