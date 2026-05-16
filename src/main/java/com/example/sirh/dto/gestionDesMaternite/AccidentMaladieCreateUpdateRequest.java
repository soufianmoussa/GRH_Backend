package com.example.sirh.dto.gestionDesMaternite;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccidentMaladieCreateUpdateRequest {

    @jakarta.validation.constraints.NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    @NotBlank(message = "La catégorie de maladie est obligatoire")
    private String categorieMaladie;

    private String dateDebutArret;
    private String dateFinArret;
    private String dateNotification;
    private String caracteristiqueArret;
    private String numConseil;
    private String dateConseil;
    private String dateCommission;
}
