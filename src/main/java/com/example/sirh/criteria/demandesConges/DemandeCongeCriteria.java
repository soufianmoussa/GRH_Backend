package com.example.sirh.criteria.demandesConges;

import com.example.sirh.enums.LeaveStatus;
import com.example.sirh.enums.LeaveType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class DemandeCongeCriteria {

    private String global;

    private Long agentId;
    private LeaveType type;
    private LeaveStatus statut;

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private LocalDate dateCreation;
}
