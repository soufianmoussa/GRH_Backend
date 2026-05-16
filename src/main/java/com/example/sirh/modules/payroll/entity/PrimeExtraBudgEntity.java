package com.example.sirh.modules.payroll.entity;
import jakarta.persistence.*;
import lombok.*;
import com.example.sirh.modules.agent.entity.Agent;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "primes_extra_budgetaires")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrimeExtraBudgEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    private String codeCentre;

    // optional (Y/N, 0/1, etc.)
    private String temoinGeneral;

    @Column(precision = 12, scale = 2)
    private BigDecimal primeBase;

    @Column(precision = 12, scale = 2)
    private BigDecimal primeResponsabilite;

    @Column(precision = 12, scale = 2)
    private BigDecimal primeComplementaire;

    @Column(precision = 12, scale = 2)
    private BigDecimal primeForfaitaire;

    @Column(precision = 12, scale = 2)
    private BigDecimal primeFinCarriere;

    @Column(precision = 12, scale = 2)
    private BigDecimal montantPrimeNette;

    @Column(precision = 12, scale = 2)
    private BigDecimal montantPrimeBrute;
}
