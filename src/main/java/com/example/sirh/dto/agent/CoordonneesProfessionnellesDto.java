package com.example.sirh.dto.agent;

import jakarta.validation.constraints.Email;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoordonneesProfessionnellesDto {
    private Long id;

    @Email(message = "n'a pas un format valide")
    private String emailPro;

    private String telFixe;
    private String telPortable;
    private String bureau;
}
