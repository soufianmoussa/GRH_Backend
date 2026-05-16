package com.example.sirh.repository.Anciennetes;

import com.example.sirh.entity.Anciennetes.AncienneteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AncienneteRepository extends JpaRepository<AncienneteEntity, Long>,
        JpaSpecificationExecutor<AncienneteEntity> {
}
