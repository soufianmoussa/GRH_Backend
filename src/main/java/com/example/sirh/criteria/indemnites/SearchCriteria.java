package com.example.sirh.criteria.indemnites;

import java.time.LocalDate;

public record SearchCriteria(
        String global,
        Long agentId,
        String rubrique,
        LocalDate searchStartDate,
        LocalDate searchEndDate,
        boolean includeUser
) {}