package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.Adresse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AdresseRepository extends JpaRepository<Adresse, Long> {
    List<Adresse> findAllByAgent_IdOrderByTypeAscIdAsc(Long agentId);

    List<Adresse> findAllByAgent_IdInOrderByAgent_IdAscTypeAscIdAsc(Collection<Long> agentIds);

    void deleteAllByAgent_Id(Long agentId);
}
