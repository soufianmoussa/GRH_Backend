package com.example.sirh.auth.service;

import com.example.sirh.auth.dto.AuthAuditLogDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface IAuditLogService {

    void logAction(String username, String action, String details, HttpServletRequest request);

    Page<AuthAuditLogDTO> searchLogs(
            String username,
            String action,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable);
}
