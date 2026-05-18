package com.example.sirh.modules.leave.repository;

import com.example.sirh.modules.leave.entity.JourFerie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface JourFerieRepository extends JpaRepository<JourFerie, Long> {

    List<JourFerie> findByDateBetweenOrderByDateAsc(LocalDate start, LocalDate end);

    @Query("SELECT j FROM JourFerie j WHERE EXTRACT(YEAR FROM j.date) = :year ORDER BY j.date")
    List<JourFerie> findByYear(@Param("year") int year);

    boolean existsByDate(LocalDate date);
}
