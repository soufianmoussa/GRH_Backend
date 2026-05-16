package com.example.sirh.modules.leave.enums;

import lombok.Getter;

/**
 * Types de congés gérés par l'application.
 * <p>
 * Chaque type expose son nombre de jours de base utilisé à l'initialisation
 * automatique du solde d'un agent pour une année donnée.
 */
@Getter
public enum LeaveType {

    ANNUEL("Congé annuel", 22),
    MALADIE("Congé de maladie", 90),
    MATERNITE("Congé de maternité", 98),
    PATERNITE("Congé de paternité", 3),
    SANS_SOLDE("Congé sans solde", 0),
    EXCEPTIONNEL("Congé exceptionnel", 10),
    COMPENSATOIRE("Congé compensatoire", 0);

    private final String label;
    private final int defaultBaseDays;

    LeaveType(String label, int defaultBaseDays) {
        this.label = label;
        this.defaultBaseDays = defaultBaseDays;
    }
}
