package com.example.sirh.modules.skills.dto;

import com.example.sirh.modules.skills.enums.NotationEnum;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetenceNotationCreateUpdateRequest {

    @NotNull(message = "Agent ID is required")
    private Long agentId;

    @NotNull(message = "Competence ID is required")
    private Long competenceId;

    @NotNull(message = "Notation is required")
    private NotationEnum notation;
}
