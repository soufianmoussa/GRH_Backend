package com.example.sirh.dto.referentielDesCompetences;

import com.example.sirh.enums.NotationEnum;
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
