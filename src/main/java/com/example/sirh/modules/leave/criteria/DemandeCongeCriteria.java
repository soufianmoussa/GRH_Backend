package com.example.sirh.modules.leave.criteria;

import com.example.sirh.modules.leave.enums.LeaveStatus;
import com.example.sirh.modules.leave.enums.LeaveType;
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
