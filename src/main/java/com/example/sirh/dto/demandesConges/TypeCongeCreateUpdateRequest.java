package com.example.sirh.dto.demandesConges;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TypeCongeCreateUpdateRequest {

    @NotBlank(message = "Le code est obligatoire.")
    private String code;

    @NotBlank(message = "Le libellé est obligatoire.")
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
