package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.AdministrativeAct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Dépôt générique sur la hiérarchie des actes administratifs (tous types
 * confondus). Les dépôts par sous-classe (ex. {@link SanctionRepository})
 * ne renvoient que les lignes du discriminateur correspondant.
 */
@Repository
public interface AdministrativeActRepository
        extends JpaRepository<AdministrativeAct, Long>, JpaSpecificationExecutor<AdministrativeAct> {

    List<AdministrativeAct> findByAgentId(Long agentId);
}
