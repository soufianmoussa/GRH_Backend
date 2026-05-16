package com.example.sirh.seeder.InitialisationMatricules;

import com.example.sirh.entity.InitialisationMatricules.MatriculeEntity;
import com.example.sirh.enums.MatriculeStatus;
import com.example.sirh.repository.InitialisationMatricules.MatriculeRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MatriculeSeeder implements DataSeeder {

    private final MatriculeRepository matriculeRepository;

    @Override
    public String getComponentName() {
        return "matricules";
    }

    @Override
    public void seed() {
        if (matriculeRepository.count() > 0) {
            System.out.println("Matricules already seeded.");
            return;
        }

        List<MatriculeEntity> matricules = List.of(
                // Matricules affectés aux agents du AgentSeeder
                new MatriculeEntity(null, "M12345", LocalDate.of(2023, 1, 15), "IT", "Développement", "Cadre", "CDI", MatriculeStatus.AFFECTE),
                new MatriculeEntity(null, "M67890", LocalDate.of(2023, 2, 20), "RH", "Recrutement", "Employé", "CDI", MatriculeStatus.AFFECTE),
                new MatriculeEntity(null, "M11223", LocalDate.of(2023, 3, 10), "Finance", "Comptabilité", "Cadre", "CDI", MatriculeStatus.AFFECTE),
                new MatriculeEntity(null, "M44556", LocalDate.of(2023, 4, 5), "IT", "Support", "Technicien", "CDD", MatriculeStatus.AFFECTE),
                new MatriculeEntity(null, "M77889", LocalDate.of(2023, 5, 12), "Logistique", "Transport", "Employé", "CDI", MatriculeStatus.AFFECTE),
                new MatriculeEntity(null, "M88990", LocalDate.of(2023, 6, 1), "IT", "Réseau", "Ingénieur", "CDI", MatriculeStatus.AFFECTE),
                new MatriculeEntity(null, "M99001", LocalDate.of(2023, 7, 10), "Marketing", "Digital", "Cadre", "CDI", MatriculeStatus.AFFECTE),
                new MatriculeEntity(null, "M10012", LocalDate.of(2023, 8, 15), "Production", "Usine", "Ouvrier", "CDI", MatriculeStatus.AFFECTE),
                new MatriculeEntity(null, "M11023", LocalDate.of(2023, 9, 1), "Ventes", "Commercial", "Cadre", "CDI", MatriculeStatus.AFFECTE),
                new MatriculeEntity(null, "M12034", LocalDate.of(2023, 10, 5), "Direction", "Générale", "Directeur", "CDI", MatriculeStatus.AFFECTE),

                // Matricules disponibles pour les tests futurs
                new MatriculeEntity(null, "M99901", LocalDate.now(), "IT", "Sécurité", "Cadre", "CDI", MatriculeStatus.DISPONIBLE),
                new MatriculeEntity(null, "M99902", LocalDate.now(), "RH", "Formation", "Employé", "CDI", MatriculeStatus.DISPONIBLE),
                new MatriculeEntity(null, "M99903", LocalDate.now(), "Finance", "Audit", "Cadre", "CDI", MatriculeStatus.DISPONIBLE),
                new MatriculeEntity(null, "M99904", LocalDate.now(), "Logistique", "Stock", "Technicien", "CDD", MatriculeStatus.DISPONIBLE),
                new MatriculeEntity(null, "M99905", LocalDate.now(), "IT", "Développement", "Ingénieur", "CDI", MatriculeStatus.DISPONIBLE)
        );

        matriculeRepository.saveAll(matricules);
        System.out.println("Seeded " + matricules.size() + " Matricule entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(matriculeRepository);
    }
}
