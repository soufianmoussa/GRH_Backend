package com.example.sirh.modules.leave.enums;

import lombok.Getter;

@Getter
public enum LeaveStatus {

    EN_ATTENTE("En attente"),
    APPROUVEE("Approuvée"),
    REJETEE("Rejetée"),
    ANNULEE("Annulée");

    private final String label;

    LeaveStatus(String label) {
        this.label = label;
    }
}
