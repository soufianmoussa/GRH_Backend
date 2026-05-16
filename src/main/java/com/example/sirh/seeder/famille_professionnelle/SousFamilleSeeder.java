package com.example.sirh.seeder.famille_professionnelle;

import com.example.sirh.entity.famille_professionnelle.FamilleProfessionnelleEntity;
import com.example.sirh.entity.famille_professionnelle.SousFamilleEntity;
import com.example.sirh.repository.famille_professionnelle.FamilleProfessionnelleRepository;
import com.example.sirh.repository.famille_professionnelle.SousFamilleRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SousFamilleSeeder implements DataSeeder {

    private final SousFamilleRepository sousFamilleRepository;
    private final FamilleProfessionnelleRepository familleProfessionnelleRepository;

    @Override
    public String getComponentName() {
        return "sous-familles";
    }

    @Override
    public void seed() {
        List<FamilleProfessionnelleEntity> familles = familleProfessionnelleRepository.findAll();
        if (familles.isEmpty()) {
            System.err.println("Required dependency (FamilleProfessionnelle) is missing. Please seed it first.");
            return;
        }

        // Mapping simple basé sur l'ordre des familles seedées
        FamilleProfessionnelleEntity adminGestion       = familles.get(0);
        FamilleProfessionnelleEntity informatique        = familles.get(1);
        FamilleProfessionnelleEntity ressourcesHumaines  = familles.get(2);
        FamilleProfessionnelleEntity financeCompta       = familles.get(3);
        FamilleProfessionnelleEntity juridique           = familles.get(4);
        FamilleProfessionnelleEntity communication       = familles.get(5);
        FamilleProfessionnelleEntity logistique          = familles.get(6);
        FamilleProfessionnelleEntity etudesPlanification = familles.get(7);

        List<SousFamilleEntity> sousFamilles = List.of(
                // Administration et Gestion
                SousFamilleEntity.builder()
                        .sousFamille("Gestion Administrative")
                        .description("Traitement du courrier, archivage et secrétariat de direction")
                        .familleProfessionnelle(adminGestion)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Gestion des Marchés Publics")
                        .description("Passation, suivi et exécution des marchés publics")
                        .familleProfessionnelle(adminGestion)
                        .build(),

                // Informatique et Systèmes d'Information
                SousFamilleEntity.builder()
                        .sousFamille("Développement Logiciel")
                        .description("Conception, développement et maintenance des applications métiers")
                        .familleProfessionnelle(informatique)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Infrastructure et Réseaux")
                        .description("Administration des serveurs, réseaux et télécommunications")
                        .familleProfessionnelle(informatique)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Sécurité des Systèmes d'Information")
                        .description("Protection des données, cybersécurité et gestion des risques IT")
                        .familleProfessionnelle(informatique)
                        .build(),

                // Ressources Humaines
                SousFamilleEntity.builder()
                        .sousFamille("Gestion des Carrières")
                        .description("Suivi des parcours professionnels, avancements et promotions")
                        .familleProfessionnelle(ressourcesHumaines)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Formation et Développement des Compétences")
                        .description("Ingénierie de formation, plans de formation et évaluation")
                        .familleProfessionnelle(ressourcesHumaines)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Gestion de la Paie et Avantages Sociaux")
                        .description("Traitement des salaires, primes et prestations sociales")
                        .familleProfessionnelle(ressourcesHumaines)
                        .build(),

                // Finance et Comptabilité
                SousFamilleEntity.builder()
                        .sousFamille("Comptabilité Générale")
                        .description("Tenue des livres comptables, états financiers et reporting")
                        .familleProfessionnelle(financeCompta)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Contrôle de Gestion")
                        .description("Suivi budgétaire, analyse des coûts et tableaux de bord")
                        .familleProfessionnelle(financeCompta)
                        .build(),

                // Juridique et Contentieux
                SousFamilleEntity.builder()
                        .sousFamille("Conseil Juridique")
                        .description("Rédaction d'avis juridiques, veille réglementaire et conformité")
                        .familleProfessionnelle(juridique)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Contentieux et Litiges")
                        .description("Gestion des recours, représentation en justice et médiation")
                        .familleProfessionnelle(juridique)
                        .build(),

                // Communication et Relations Publiques
                SousFamilleEntity.builder()
                        .sousFamille("Communication Institutionnelle")
                        .description("Stratégie de communication, identité visuelle et événementiel")
                        .familleProfessionnelle(communication)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Communication Digitale")
                        .description("Gestion des plateformes numériques, réseaux sociaux et site web")
                        .familleProfessionnelle(communication)
                        .build(),

                // Logistique et Moyens Généraux
                SousFamilleEntity.builder()
                        .sousFamille("Gestion du Patrimoine Immobilier")
                        .description("Maintenance des bâtiments, aménagement et gestion des espaces")
                        .familleProfessionnelle(logistique)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Approvisionnement et Stock")
                        .description("Gestion des achats, stockage et distribution des fournitures")
                        .familleProfessionnelle(logistique)
                        .build(),

                // Études et Planification
                SousFamilleEntity.builder()
                        .sousFamille("Planification Stratégique")
                        .description("Élaboration des plans de développement et suivi des indicateurs")
                        .familleProfessionnelle(etudesPlanification)
                        .build(),
                SousFamilleEntity.builder()
                        .sousFamille("Études et Statistiques")
                        .description("Réalisation d'études sectorielles, enquêtes et analyses statistiques")
                        .familleProfessionnelle(etudesPlanification)
                        .build()
        );

        sousFamilleRepository.saveAll(sousFamilles);
        System.out.println("Seeded " + sousFamilles.size() + " SousFamille entries successfully.");
    }

    @Override
    public void clear() {
        sousFamilleRepository.deleteAll();
        System.out.println("Cleared SousFamille data successfully.");
    }
}
