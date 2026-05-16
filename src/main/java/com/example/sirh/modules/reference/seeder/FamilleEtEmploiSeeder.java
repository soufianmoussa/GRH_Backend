package com.example.sirh.modules.reference.seeder;

import com.example.sirh.modules.reference.entity.EmploiEntity;
import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import com.example.sirh.modules.reference.repository.EmploiRepository;
import com.example.sirh.modules.reference.repository.FamilleEmploiRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FamilleEtEmploiSeeder implements DataSeeder {

    private final FamilleEmploiRepository familleEmploiRepository;
    private final EmploiRepository emploiRepository;

    @Override
    public String getComponentName() {
        return "famille-et-emploi";
    }

    @Override
    public void seed() {
        // --- 1. Seed FamilleEmploi entries ---
        List<FamilleEmploiEntity> familles = List.of(
                FamilleEmploiEntity.builder()
                        .famillesEmploi("Pilotage et Stratégie")
                        .description("Métiers liés à la direction, au pilotage stratégique et à l'aide à la décision")
                        .build(),
                FamilleEmploiEntity.builder()
                        .famillesEmploi("Gestion et Administration")
                        .description("Métiers liés à la gestion administrative, logistique et aux moyens généraux")
                        .build(),
                FamilleEmploiEntity.builder()
                        .famillesEmploi("Systèmes d'Information et Digital")
                        .description("Métiers liés à l'informatique, au digital et aux nouvelles technologies")
                        .build(),
                FamilleEmploiEntity.builder()
                        .famillesEmploi("Ressources Humaines")
                        .description("Métiers liés à la gestion du capital humain et au développement des compétences")
                        .build(),
                FamilleEmploiEntity.builder()
                        .famillesEmploi("Finance et Comptabilité")
                        .description("Métiers liés à la gestion financière, budgétaire et comptable")
                        .build()
        );

        List<FamilleEmploiEntity> savedFamilles = familleEmploiRepository.saveAll(familles);
        System.out.println("Seeded " + savedFamilles.size() + " FamilleEmploi entries successfully.");

        // --- 2. Seed Emploi entries linked to their parent famille ---
        FamilleEmploiEntity pilotage      = savedFamilles.get(0);
        FamilleEmploiEntity gestion       = savedFamilles.get(1);
        FamilleEmploiEntity si            = savedFamilles.get(2);
        FamilleEmploiEntity rh            = savedFamilles.get(3);
        FamilleEmploiEntity finance       = savedFamilles.get(4);

        List<EmploiEntity> emplois = List.of(
                // Pilotage et Stratégie
                EmploiEntity.builder()
                        .emploi("Directeur Général")
                        .description("Responsable de la stratégie globale de l'organisation")
                        .familleEmploi(pilotage)
                        .build(),
                EmploiEntity.builder()
                        .emploi("Conseiller Stratégique")
                        .description("Apporte une expertise pour la définition des orientations")
                        .familleEmploi(pilotage)
                        .build(),

                // Gestion et Administration
                EmploiEntity.builder()
                        .emploi("Gestionnaire Administratif")
                        .description("Assure le suivi des dossiers administratifs courants")
                        .familleEmploi(gestion)
                        .build(),
                EmploiEntity.builder()
                        .emploi("Responsable Logistique")
                        .description("Coordination des flux et des moyens matériels")
                        .familleEmploi(gestion)
                        .build(),

                // Systèmes d'Information et Digital
                EmploiEntity.builder()
                        .emploi("Développeur Fullstack")
                        .description("Conçoit et développe des applications web de bout en bout")
                        .familleEmploi(si)
                        .build(),
                EmploiEntity.builder()
                        .emploi("Administrateur Systèmes")
                        .description("Gère les serveurs et l'infrastructure informatique")
                        .familleEmploi(si)
                        .build(),
                EmploiEntity.builder()
                        .emploi("Data Analyst")
                        .description("Analyse les données pour l'aide à la décision")
                        .familleEmploi(si)
                        .build(),

                // Ressources Humaines
                EmploiEntity.builder()
                        .emploi("Chargé de Recrutement")
                        .description("Gère le processus de sélection des nouveaux collaborateurs")
                        .familleEmploi(rh)
                        .build(),
                EmploiEntity.builder()
                        .emploi("Gestionnaire de Paie")
                        .description("Assure la production de la paie et les déclarations sociales")
                        .familleEmploi(rh)
                        .build(),

                // Finance et Comptabilité
                EmploiEntity.builder()
                        .emploi("Contrôleur de Gestion")
                        .description("Analyse les coûts et assure le suivi budgétaire")
                        .familleEmploi(finance)
                        .build(),
                EmploiEntity.builder()
                        .emploi("Comptable")
                        .description("Enregistre les opérations comptables et établit les bilans")
                        .familleEmploi(finance)
                        .build()
        );

        emploiRepository.saveAll(emplois);
        System.out.println("Seeded " + emplois.size() + " Emploi entries successfully.");
    }

    @Override
    public void clear() {
        emploiRepository.deleteAll();
        familleEmploiRepository.deleteAll();
        System.out.println("Cleared FamilleEmploi and Emploi data successfully.");
    }
}
