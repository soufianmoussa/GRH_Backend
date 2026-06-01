package com.example.sirh.modules.onboarding.entity;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.enums.OnboardingStepStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "onboarding_steps", uniqueConstraints = {
        @UniqueConstraint(name = "uk_onboarding_step_key", columnNames = {"process_id", "step_key"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "process_id", nullable = false)
    private OnboardingProcess process;

    @Enumerated(EnumType.STRING)
    @Column(name = "step_key", nullable = false, length = 40)
    private OnboardingStepType stepType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private OnboardingStepStatus status = OnboardingStepStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by_id")
    private User completedBy;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
