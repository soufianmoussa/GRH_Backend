package com.example.sirh.modules.organization.dto;

import lombok.*;

/**
 * KPI bundle for the historique-affectations audit center.
 *
 * <p>All counters except {@code postesLiberes} are scoped by the filter criteria
 * passed to the stats endpoint. {@code postesLiberes} is a global state metric:
 * the number of postes currently with no ACTIVE affectation.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AuditCenterStatsDto {

    private long totalMouvements;
    private long affectationsActives;
    private long transferts;
    private long postesLiberes;
    private long affectationsCloturees;
}
