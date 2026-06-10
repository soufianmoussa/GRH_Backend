package com.example.sirh.modules.agent.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoordonneesProfessionnellesDto {
    private Long id;

    // Longueurs alignées sur agent_coordonnees_pro (email_pro 120, tel_* 20, bureau 80).
    @Email(message = "n'a pas un format valide")
    @Size(max = 120, message = "maximum 120 caractères autorisés")
    private String emailPro;

    @Size(max = 20, message = "maximum 20 caractères autorisés")
    private String telFixe;

    @Size(max = 20, message = "maximum 20 caractères autorisés")
    private String telPortable;

    @Size(max = 80, message = "maximum 80 caractères autorisés")
    private String bureau;
}
