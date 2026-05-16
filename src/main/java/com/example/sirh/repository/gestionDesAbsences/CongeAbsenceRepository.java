package com.example.sirh.repository.gestionDesAbsences;

import com.example.sirh.entity.gestionDesAbsences.CongeAbsence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CongeAbsenceRepository extends JpaRepository<CongeAbsence, Long>,
        JpaSpecificationExecutor<CongeAbsence> {
    long countByDateDebutLessThanEqualAndDateFinGreaterThanEqual(LocalDate date1, LocalDate date2);
    List<CongeAbsence> findByDateDebutLessThanEqualAndDateFinGreaterThanEqual(LocalDate date1, LocalDate date2);
}