package com.example.sirh.modules.onboarding.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.MatriculeEntity;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.onboarding.enums.OnboardingCompletionMode;
import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "onboarding_processes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingProcess {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "matricule_id", nullable = false)
    private MatriculeEntity matricule;

    /** Poste prévu pour l'agent, choisi par l'Admin à l'invitation ; l'affectation réelle est
     *  créée automatiquement à la validation finale du dossier. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poste_id")
    private PosteEntity poste;

    @Enumerated(EnumType.STRING)
    @Column(name = "completion_mode", nullable = false, length = 30)
    @Builder.Default
    private OnboardingCompletionMode completionMode = OnboardingCompletionMode.SELF_SERVICE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private OnboardingStatus status = OnboardingStatus.PROFILE_INCOMPLETE;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_step", length = 40)
    private OnboardingStepType currentStep;

    @Column(name = "started_at", nullable = false)
    @Builder.Default
    private LocalDateTime startedAt = LocalDateTime.now();

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by_id")
    private User submittedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validated_by_id")
    private User validatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rejected_by_id")
    private User rejectedBy;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
