package com.example.sirh.modules.auth.repository;

import com.example.sirh.modules.auth.entity.AuthAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthAuditLogRepository extends JpaRepository<AuthAuditLog, Long>, JpaSpecificationExecutor<AuthAuditLog> {
}
