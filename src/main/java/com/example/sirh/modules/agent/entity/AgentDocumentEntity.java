package com.example.sirh.modules.agent.entity;

import com.example.sirh.modules.agent.enums.AgentDocumentStatus;
import com.example.sirh.modules.agent.enums.AgentDocumentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "agent_documents", indexes = {
        @Index(name = "idx_agent_document_agent", columnList = "agent_id"),
        @Index(name = "idx_agent_document_type", columnList = "document_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentDocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 40)
    private AgentDocumentType documentType;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(name = "issued_at")
    private LocalDate issuedAt;

    @Column(name = "expires_at")
    private LocalDate expiresAt;

    /** Review lifecycle — defaults to PENDING_REVIEW on creation. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    @Builder.Default
    private AgentDocumentStatus status = AgentDocumentStatus.PENDING_REVIEW;

    /** Username of the admin who validated/rejected the document. Free text — avoids coupling to User entity. */
    @Column(name = "reviewed_by", length = 150)
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
