package com.example.sirh.entity.demandesConges;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "types_conge",
       uniqueConstraints = @UniqueConstraint(name = "uk_type_conge_code", columnNames = "code"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TypeCongeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Matches the LeaveType enum value (e.g. ANNUEL, MALADIE). */
    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String label;

    /** Whether this type deducts from the agent's balance on approval. */
    @Builder.Default
    @Column(nullable = false)
    private Boolean deductible = false;

    /** Whether a file attachment is required. */
    @Builder.Default
    @Column(nullable = false)
    private Boolean requiresAttachment = false;

    /** Whether a medical certificate is specifically required. */
    @Builder.Default
    @Column(nullable = false)
    private Boolean requiresMedicalCertificate = false;

    /** Maximum allowed duration in days (null = no limit). */
    private Integer maxDurationDays;

    /** Minimum advance notice in days before the start date (null = no constraint). */
    private Integer minAdvanceNoticeDays;

    /** Whether this type is available for new requests. */
    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    /** Whether duration should count working days only (excludes weekends + holidays). */
    @Builder.Default
    @Column(nullable = false)
    private Boolean countsWorkingDaysOnly = true;

    /** Whether this type requires approval or is auto-approved. */
    @Builder.Default
    @Column(nullable = false)
    private Boolean requiresApproval = true;

    /** Default base days for balance initialization. */
    @Builder.Default
    @Column(nullable = false)
    private Integer defaultBaseDays = 0;
}
