package com.example.sirh.modules.communications.repository;

import com.example.sirh.modules.communications.entity.CommunicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CommunicationRepository extends JpaRepository<CommunicationEntity, Long>, JpaSpecificationExecutor<CommunicationEntity> {}
