package com.example.sirh.modules.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Corps des actions de workflow. Le {@code reason} est obligatoire pour un rejet
 * (motif communiqué à l'agent), optionnel pour les autres transitions.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActTransitionRequest {

    private String reason;
}
