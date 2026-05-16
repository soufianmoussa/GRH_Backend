package com.example.sirh.dto.demandesConges;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TypeCongeDto {
    private Long id;
    private String code;
    private String label;
    private Boolean deductible;
    private Boolean requiresAttachment;
    private Boolean requiresMedicalCertificate;
    private Integer maxDurationDays;
    private Integer minAdvanceNoticeDays;
    private Boolean active;
    private Boolean countsWorkingDaysOnly;
    private Boolean requiresApproval;
    private Integer defaultBaseDays;
}
