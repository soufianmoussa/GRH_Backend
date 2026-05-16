package com.example.sirh.repository.communications;

import com.example.sirh.entity.communications.CommunicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CommunicationRepository extends JpaRepository<CommunicationEntity, Long>, JpaSpecificationExecutor<CommunicationEntity> {}
