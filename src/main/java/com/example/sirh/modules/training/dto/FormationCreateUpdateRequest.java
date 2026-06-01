package com.example.sirh.modules.training.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormationCreateUpdateRequest {

    /**
     * Optional target agent. When null, the formation is attached to the
     * currently authenticated user's agent (self-service path used by the
     * agent onboarding wizard). When set, it is attached to the explicit
     * agent — used by the admin assisted wizard where the logged-in user
     * (the RH) is not the agent owning the record.
     */
    private Long agentId;

    private String intituleStage;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String intituleFormation;
}
