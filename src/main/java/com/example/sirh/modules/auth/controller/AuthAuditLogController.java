package com.example.sirh.modules.auth.controller;

import com.example.sirh.modules.auth.dto.AuthAuditLogDTO;
import com.example.sirh.modules.auth.service.IAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin/auth-audit")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AuthAuditLogController {

    private final IAuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<Page<AuthAuditLogDTO>> searchLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String action,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Pageable pageable) {
        return ResponseEntity.ok(auditLogService.searchLogs(username, action, from, to, pageable));
    }
}
