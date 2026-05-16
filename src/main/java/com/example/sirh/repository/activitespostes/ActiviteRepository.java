package com.example.sirh.repository.activitespostes;

import com.example.sirh.entity.activitespostes.Activite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActiviteRepository extends JpaRepository<Activite, Long>,
        JpaSpecificationExecutor<Activite> {

    List<Activite> findByPosteTravailId(Long posteTravailId);

    boolean existsByPosteTravailId(Long posteTravailId);

    boolean existsByDesignationObjetIgnoreCaseAndPosteTravailId(String designationObjet, Long posteTravailId);

    boolean existsByDesignationObjetIgnoreCaseAndPosteTravailIdAndIdNot(String designationObjet, Long posteTravailId, Long id);
}
