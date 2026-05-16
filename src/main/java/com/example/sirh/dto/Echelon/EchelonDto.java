package com.example.sirh.dto.Echelon;

import com.example.sirh.dto.echelle.EchelleDto;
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
