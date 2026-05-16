package com.example.sirh.modules.reference.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FamilleProfessionnelleDto {
    private Long id;
    private String famille;
    private String description;
}
