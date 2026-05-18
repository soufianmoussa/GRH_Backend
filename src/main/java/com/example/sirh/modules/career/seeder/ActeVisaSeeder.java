package com.example.sirh.modules.career.seeder;

import com.example.sirh.modules.career.entity.ActeVisaEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.repository.ActeVisaRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ActeVisaSeeder implements DataSeeder {

    private final ActeVisaRepository acteVisaRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "actes_visa";
    }

    @Override
    public void seed() {
        Agent agent = agentRepository.findAll().stream().findFirst().orElseThrow(() -> new RuntimeException("No agent found for seeding"));

        List<ActeVisaEntity> records = List.of(
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2023, 1, 10)).acte("Nomination").typeActe("Recrutement").imputation("Budget Général").anneeVisa("2023").numeroVisa("V-1001").dateEnvoiCED(LocalDate.of(2023, 1, 5)).dateAncienneteAdmin(LocalDate.of(2023, 1, 10)).dateAncienneteCadre(LocalDate.of(2023, 1, 10)).dateAncienneteGrade(LocalDate.of(2023, 1, 10)).dateAncienneteEchelon(LocalDate.of(2023, 1, 10)).corpsActe("Corps de la nomination").build(),
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2023, 3, 15)).acte("Avancement").typeActe("Echelon").imputation("Budget Général").anneeVisa("2023").numeroVisa("V-1002").dateEnvoiCED(LocalDate.of(2023, 3, 10)).dateAncienneteAdmin(LocalDate.of(2022, 1, 10)).dateAncienneteCadre(LocalDate.of(2022, 1, 10)).dateAncienneteGrade(LocalDate.of(2022, 1, 10)).dateAncienneteEchelon(LocalDate.of(2023, 3, 15)).corpsActe("Corps de l'avancement").build(),
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2023, 5, 20)).acte("Mutation").typeActe("Mouvement").imputation("Non Applicable").anneeVisa("2023").numeroVisa("V-1003").dateEnvoiCED(LocalDate.of(2023, 5, 15)).dateAncienneteAdmin(LocalDate.of(2022, 1, 10)).dateAncienneteCadre(LocalDate.of(2022, 1, 10)).dateAncienneteGrade(LocalDate.of(2022, 1, 10)).dateAncienneteEchelon(LocalDate.of(2023, 3, 15)).corpsActe("Corps de la mutation").build(),
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2023, 6, 10)).acte("Détachement").typeActe("Mouvement").imputation("Organisme d'accueil").anneeVisa("2023").numeroVisa("V-1004").dateEnvoiCED(LocalDate.of(2023, 6, 5)).dateAncienneteAdmin(LocalDate.of(2022, 1, 10)).dateAncienneteCadre(LocalDate.of(2022, 1, 10)).dateAncienneteGrade(LocalDate.of(2022, 1, 10)).dateAncienneteEchelon(LocalDate.of(2023, 3, 15)).corpsActe("Détachement validé").build(),
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2023, 8, 1)).acte("Promotion").typeActe("Grade").imputation("Budget Général").anneeVisa("2023").numeroVisa("V-1005").dateEnvoiCED(LocalDate.of(2023, 7, 25)).dateAncienneteAdmin(LocalDate.of(2022, 1, 10)).dateAncienneteCadre(LocalDate.of(2022, 1, 10)).dateAncienneteGrade(LocalDate.of(2023, 8, 1)).dateAncienneteEchelon(LocalDate.of(2023, 8, 1)).corpsActe("Promotion au grade supérieur").build(),
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2023, 10, 15)).acte("Mise en disponibilité").typeActe("Mouvement").imputation("Non Applicable").anneeVisa("2023").numeroVisa("V-1006").dateEnvoiCED(LocalDate.of(2023, 10, 10)).dateAncienneteAdmin(LocalDate.of(2022, 1, 10)).dateAncienneteCadre(LocalDate.of(2022, 1, 10)).dateAncienneteGrade(LocalDate.of(2023, 8, 1)).dateAncienneteEchelon(LocalDate.of(2023, 8, 1)).corpsActe("Arrêt de traitement pour dispo").build(),
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2024, 1, 10)).acte("Réintégration").typeActe("Mouvement").imputation("Budget Général").anneeVisa("2024").numeroVisa("V-2001").dateEnvoiCED(LocalDate.of(2024, 1, 5)).dateAncienneteAdmin(LocalDate.of(2023, 1, 10)).dateAncienneteCadre(LocalDate.of(2023, 1, 10)).dateAncienneteGrade(LocalDate.of(2024, 1, 10)).dateAncienneteEchelon(LocalDate.of(2024, 1, 10)).corpsActe("Reprise du travail").build(),
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2024, 3, 5)).acte("Avancement").typeActe("Echelon").imputation("Budget Général").anneeVisa("2024").numeroVisa("V-2002").dateEnvoiCED(LocalDate.of(2024, 3, 1)).dateAncienneteAdmin(LocalDate.of(2023, 1, 10)).dateAncienneteCadre(LocalDate.of(2023, 1, 10)).dateAncienneteGrade(LocalDate.of(2024, 1, 10)).dateAncienneteEchelon(LocalDate.of(2024, 3, 5)).corpsActe("Nouvel échelon validé").build(),
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2024, 5, 20)).acte("Titularisation").typeActe("Statut").imputation("Budget Général").anneeVisa("2024").numeroVisa("V-2003").dateEnvoiCED(LocalDate.of(2024, 5, 15)).dateAncienneteAdmin(LocalDate.of(2023, 1, 10)).dateAncienneteCadre(LocalDate.of(2023, 1, 10)).dateAncienneteGrade(LocalDate.of(2024, 1, 10)).dateAncienneteEchelon(LocalDate.of(2024, 3, 5)).corpsActe("Agent titularisé").build(),
                ActeVisaEntity.builder().agent(agent).dateEffet(LocalDate.of(2024, 8, 1)).acte("Sanction").typeActe("Disciplinaire").imputation("Non Applicable").anneeVisa("2024").numeroVisa("V-2004").dateEnvoiCED(LocalDate.of(2024, 7, 28)).dateAncienneteAdmin(LocalDate.of(2023, 1, 10)).dateAncienneteCadre(LocalDate.of(2023, 1, 10)).dateAncienneteGrade(LocalDate.of(2024, 1, 10)).dateAncienneteEchelon(LocalDate.of(2024, 3, 5)).corpsActe("Avertissement acté").build()
        );

        acteVisaRepository.saveAll(records);
        System.out.println("Seeded " + records.size() + " static ActeVisa successfully.");
    }

    @Override
    public void clear() {
        acteVisaRepository.deleteAll();
        System.out.println("Cleared ActeVisa successfully.");
    }
}
