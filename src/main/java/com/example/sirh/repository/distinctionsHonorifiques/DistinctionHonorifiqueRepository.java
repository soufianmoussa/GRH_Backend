package com.example.sirh.repository.distinctionsHonorifiques;

import com.example.sirh.entity.distinctionsHonorifiques.DistinctionHonorifique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DistinctionHonorifiqueRepository extends JpaRepository<DistinctionHonorifique, Long> , JpaSpecificationExecutor<DistinctionHonorifique> {
}
