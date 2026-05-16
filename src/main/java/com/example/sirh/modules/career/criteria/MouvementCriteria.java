package com.example.sirh.modules.career.criteria;



import com.example.sirh.modules.career.enums.TypeActe;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MouvementCriteria {

    private String global;
    private String matricule;
    private Long agentId;
    private TypeActe typeActe;
    private LocalDate dateEffetFrom;
    private LocalDate dateEffetTo;
    private java.util.Set<Long> agentIds;
}