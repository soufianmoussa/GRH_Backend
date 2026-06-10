package com.example.sirh.modules.documents.entity;

import com.example.sirh.modules.career.entity.AdministrativeAct;
import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import com.example.sirh.modules.training.entity.FormationEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.AgentDocumentEntity;
import com.example.sirh.modules.agent.entity.DemandeModification;
import com.example.sirh.modules.leave.entity.DemandeCongeEntity;
import com.example.sirh.modules.documents.enums.FileCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "stored_files", indexes = {
        @Index(name = "idx_stored_file_agent", columnList = "agent_id"),
        @Index(name = "idx_stored_file_category", columnList = "file_category"),
        @Index(name = "idx_stored_file_demande_conge", columnList = "demande_conge_id"),
        @Index(name = "idx_stored_file_agent_document", columnList = "agent_document_id"),
        @Index(name = "idx_stored_file_administrative_act", columnList = "administrative_act_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoredFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String objectName;

    @Column(nullable = false)
    private String originalFileName;

    @Column(nullable = false, length = 100)
    private String contentType;

    @Column(nullable = false)
    private Long size;

    @Column(nullable = false)
    private String bucketName;

    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FileCategory fileCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_conge_id")
    private DemandeCongeEntity demandeConge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_modification_id")
    private DemandeModification demandeModification;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diplome_id")
    private DiplomeEntity diplome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formation_id")
    private FormationEntity formation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_document_id")
    private AgentDocumentEntity agentDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrative_act_id")
    private AdministrativeAct administrativeAct;
}
