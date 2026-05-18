package com.example.sirh.modules.auth.service.impl;

import com.example.sirh.modules.auth.service.*;

import com.example.sirh.modules.auth.dto.AuthAuditLogDTO;
import com.example.sirh.modules.auth.entity.AuthAuditLog;
import com.example.sirh.modules.auth.repository.AuthAuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements IAuditLogService {

    private final AuthAuditLogRepository auditLogRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(String username, String action, String details, HttpServletRequest request) {
        String ipAddress = extractIpAddress(request);

        AuthAuditLog log = AuthAuditLog.builder()
                .username(username != null ? username : "anonymous")
                .action(action)
                .ipAddress(ipAddress)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();

        auditLogRepository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuthAuditLogDTO> searchLogs(
            String username,
            String action,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable) {
        return auditLogRepository.findAll(auditLogSpecification(username, action, from, to), pageable)
                .map(this::mapToDTO);
    }

    private String extractIpAddress(HttpServletRequest request) {
        if (request == null) return "unknown";
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }

    private Specification<AuthAuditLog> auditLogSpecification(
            String username,
            String action,
            LocalDateTime from,
            LocalDateTime to) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (username != null && !username.isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("username")),
                        "%" + username.trim().toLowerCase() + "%"
                ));
            }

            if (action != null && !action.isBlank()) {
                predicates.add(cb.equal(root.get("action"), action.trim()));
            }

            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("timestamp"), from));
            }

            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("timestamp"), to));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private AuthAuditLogDTO mapToDTO(AuthAuditLog log) {
        return new AuthAuditLogDTO(
                log.getId(),
                log.getUsername(),
                log.getAction(),
                log.getIpAddress(),
                log.getTimestamp(),
                log.getDetails()
        );
    }
}
