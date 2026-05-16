package com.example.sirh.modules.payroll.criteria;

import java.time.LocalDate;

public record SearchCriteria(
        String global,
        Long agentId,
        String rubrique,
        LocalDate searchStartDate,
        LocalDate searchEndDate,
        boolean includeUser
) {}