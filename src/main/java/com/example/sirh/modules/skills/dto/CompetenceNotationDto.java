package com.example.sirh.modules.skills.dto;

import com.example.sirh.modules.skills.enums.NotationEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetenceNotationDto {
    private Long id;
    private Long agentId;
    private String agentName;
    private Long competenceId;
    private String competenceName;
    private NotationEnum notation;
    private String notationLabel;
}
