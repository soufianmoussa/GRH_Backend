package com.example.sirh.repository.demandesConges;

import com.example.sirh.entity.demandesConges.TypeCongeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TypeCongeRepository extends JpaRepository<TypeCongeEntity, Long> {

    Optional<TypeCongeEntity> findByCode(String code);

    boolean existsByCode(String code);

    List<TypeCongeEntity> findByActiveTrue();
}
