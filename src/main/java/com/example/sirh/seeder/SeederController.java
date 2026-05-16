package com.example.sirh.shared.seeder;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seed")
@RequiredArgsConstructor
public class SeederController {

    private final List<DataSeeder> seeders;

    @PostMapping("/{componentName}")
    public ResponseEntity<Map<String, String>> seedComponent(@PathVariable String componentName) {
        for (DataSeeder seeder : seeders) {
            if (seeder.getComponentName().equalsIgnoreCase(componentName)) {
                try {
                    seeder.seed();
                    return ResponseEntity.ok(Map.of("message", "Seeding executed for component: " + componentName));
                } catch (Exception e) {
                    return ResponseEntity.internalServerError().body(Map.of("error", "Error seeding " + componentName + ": " + e.getMessage()));
                }
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{componentName}")
    public ResponseEntity<Map<String, String>> clearComponent(@PathVariable String componentName) {
        for (DataSeeder seeder : seeders) {
            if (seeder.getComponentName().equalsIgnoreCase(componentName)) {
                try {
                    seeder.clear();
                    return ResponseEntity.ok(Map.of("message", "Data cleared for component: " + componentName));
                } catch (Exception e) {
                    return ResponseEntity.internalServerError().body(Map.of("error", "Error clearing " + componentName + ": " + e.getMessage()));
                }
            }
        }
        return ResponseEntity.notFound().build();
    }

    // --- NEW METHOD: SEED ALL IN SPECIFIC ORDER ---
    @PostMapping("/all")
    public ResponseEntity<Map<String, Object>> seedAllInOrder() {
        // The exact order required for relational integrity
        List<String> seedingOrder = List.of(
                "unites-structurelles",
                "familles-professionnelles",
                "sous-familles",
                "famille-et-emploi",
                "postes-travail",
                "activites",
                "fonctions",
                "postes",
                "matricules",
                "agents",
                "agent_adresse",
                "agent_conjoint",
                "agent_coord_bancaires",
                "agent_coord_pro",
                "agent_enfant",
                "affectationsAgentPoste",
                "responsables-unite",
                "users",
                "mouvements",
                "distinctionsHonorifiques",
                "caisseRetraite",
                "groupes-competences",
                "competences",
                "competence-notations",
                "types-etablissement",
                "etablissements",
                "formations-initiales",
                "specialites-diplome",
                "niveaux-diplome",
                "diplomes",
                "consultation-formations",
                "demande-attestations",
                "mes-competences",
                "situation-actuelle",
                "primes-extra-budg",
                "jours-feries",
                "types-conge",
                "demandes-conges",
                "conges_maternite",
                "accidents_maladie",
                "actes_visa",
                "situation_echelle",
                "situation_echelons",
                "agent_echelons",
                "indemnites-complementaires",
                "indemnites-permanentes",
                "prets_financiers",
                "conges_maternite",
                "anciennetes",
                "communications",
                "services_anterieurs",
                "avancements",
                "gestion-absences",
                "notes-annuelles",
                "storage"
                );

        List<String> successfulSeeds = new ArrayList<>();
        List<String> failedSeeds = new ArrayList<>();

        for (String componentName : seedingOrder) {
            boolean seederFound = false;

            for (DataSeeder seeder : seeders) {
                if (seeder.getComponentName().equalsIgnoreCase(componentName)) {
                    seederFound = true;
                    try {
                        seeder.seed();
                        successfulSeeds.add(componentName);
                    } catch (Exception e) {
                        failedSeeds.add(componentName + " (Error: " + e.getMessage() + ")");
                    }
                    break; // Move to the next component in the ordered list
                }
            }

            if (!seederFound) {
                failedSeeds.add(componentName + " (Warning: Seeder class not found or not implemented yet)");
            }
        }

        // Return a detailed report
        Map<String, Object> response = Map.of(
                "message", "Sequential seeding process completed.",
                "successful", successfulSeeds,
                "failed_or_missing", failedSeeds
        );

        return ResponseEntity.ok(response);
    }
}