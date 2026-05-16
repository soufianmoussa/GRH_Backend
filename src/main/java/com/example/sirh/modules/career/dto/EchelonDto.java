package com.example.sirh.modules.career.dto;

import com.example.sirh.modules.career.dto.EchelleDto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EchelonDto {

    private Long id;

    private String echelon;

    private String description;

    private EchelleDto echelle;
}
