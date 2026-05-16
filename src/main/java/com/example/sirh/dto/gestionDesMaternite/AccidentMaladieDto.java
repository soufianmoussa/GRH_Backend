package com.example.sirh.dto.gestionDesMaternite;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccidentMaladieDto {

    private Long id;
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;
    private String categorieMaladie;
    private String dateDebutArret;
    private String dateFinArret;
    private String dateNotification;
    private String caracteristiqueArret;
    private String numConseil;
    private String dateConseil;
    private String dateCommission;
}
