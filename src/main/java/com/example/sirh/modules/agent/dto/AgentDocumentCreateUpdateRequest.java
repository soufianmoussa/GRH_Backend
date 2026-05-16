package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.agent.enums.AgentDocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentDocumentCreateUpdateRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    @NotNull(message = "Le type de document est obligatoire")
    private AgentDocumentType documentType;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
    private String title;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    private LocalDate issuedAt;

    private LocalDate expiresAt;
}
