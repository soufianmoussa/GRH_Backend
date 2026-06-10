package com.example.sirh.modules.documents.dto;

import com.example.sirh.modules.documents.enums.FileCategory;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoredFileDto {

    private Long id;
    private String originalFileName;
    private String contentType;
    private Long size;
    private LocalDateTime uploadedAt;
    private FileCategory fileCategory;
    private Long agentId;
    private Long demandeCongeId;
    private Long demandeModificationId;
    private Long diplomeId;
    private Long formationId;
    private Long agentDocumentId;
    private Long administrativeActId;
    private String url;
}
