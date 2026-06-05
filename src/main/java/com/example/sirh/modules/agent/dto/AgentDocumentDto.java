package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.agent.enums.AgentDocumentStatus;
import com.example.sirh.modules.agent.enums.AgentDocumentType;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentDocumentDto {

    private Long id;
    private Long agentId;

    private AgentDocumentType documentType;
    private String title;
    private String description;
    private LocalDate issuedAt;
    private LocalDate expiresAt;

    /** Review lifecycle exposed to the front. */
    private AgentDocumentStatus status;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private String rejectionReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String fileName;
    private String fileContentType;
    private Long fileSize;
    private String fileUrl;
}
