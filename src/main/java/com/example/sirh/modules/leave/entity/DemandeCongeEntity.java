package com.example.sirh.modules.leave.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.leave.enums.LeaveStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demandes_conges")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeCongeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    /**
     * Code du type de conge, reference dans {@code types_conge}. Volontairement un code libre
     * et non une enumeration : les types sont administrables depuis le parametrage.
     * La valeur est validee a la creation de la demande (le type doit exister et etre actif).
     */
    @Column(nullable = false, length = 30)
    private String type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeaveStatus statut;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    private Integer duree;

    private LocalDate dateCreation;

    @Column(length = 500)
    private String commentaire;

    @OneToMany(mappedBy = "demandeConge", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StoredFile> documents = new ArrayList<>();
}
