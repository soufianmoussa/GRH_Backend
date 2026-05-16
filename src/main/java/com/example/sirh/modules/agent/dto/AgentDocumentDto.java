package com.example.sirh.modules.agent.dto;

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

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Name of the uploaded file, if any. */
    private String fileName;
    /** Content-type of the uploaded file, if any. */
    private String fileContentType;
    /** Size of the uploaded file in bytes, if any. */
    private Long fileSize;
    /** Pre-signed URL to download/preview the file. */
    private String fileUrl;
}
