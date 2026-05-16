package com.example.sirh.modules.reference.repository;

import com.example.sirh.modules.reference.entity.DistinctionHonorifique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DistinctionHonorifiqueRepository extends JpaRepository<DistinctionHonorifique, Long> , JpaSpecificationExecutor<DistinctionHonorifique> {
}
