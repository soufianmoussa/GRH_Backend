package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UniteStructurelleRepository extends JpaRepository<UniteStructurelleEntity, Long>,
        JpaSpecificationExecutor<UniteStructurelleEntity> {

    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);

    /** Vrai si l'unité possède au moins une sous-unité non archivée. */
    boolean existsByParentIdAndDateArchiveIsNull(Long parentId);
}