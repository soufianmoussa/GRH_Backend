package com.example.sirh.seeder.famille_professionnelle;

import com.example.sirh.entity.famille_professionnelle.FamilleProfessionnelleEntity;
import com.example.sirh.repository.famille_professionnelle.FamilleProfessionnelleRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FamilleProfessionnelleSeeder implements DataSeeder {

    private final FamilleProfessionnelleRepository familleProfessionnelleRepository;

    @Override
    public String getComponentName() {
        return "familles-professionnelles";
    }

    @Override
    public void seed() {
        List<FamilleProfessionnelleEntity> familles = List.of(
                FamilleProfessionnelleEntity.builder()
                        .famille("Administration et Gestion")
                        .description("Famille regroupant les métiers liés à la gestion administrative, financière et organisationnelle")
                        .build(),
                FamilleProfessionnelleEntity.builder()
                        .famille("Informatique et Systèmes d'Information")
                        .description("Famille regroupant les métiers liés au développement, à l'exploitation et à la sécurité des systèmes d'information")
                        .build(),
                FamilleProfessionnelleEntity.builder()
                        .famille("Ressources Humaines")
                        .description("Famille regroupant les métiers liés à la gestion du personnel, au recrutement et à la formation")
                        .build(),
                FamilleProfessionnelleEntity.builder()
                        .famille("Finance et Comptabilité")
                        .description("Famille regroupant les métiers liés à la comptabilité, au budget et au contrôle de gestion")
                        .build(),
                FamilleProfessionnelleEntity.builder()
                        .famille("Juridique et Contentieux")
                        .description("Famille regroupant les métiers liés au conseil juridique, à la réglementation et au contentieux")
                        .build(),
                FamilleProfessionnelleEntity.builder()
                        .famille("Communication et Relations Publiques")
                        .description("Famille regroupant les métiers liés à la communication interne, externe et aux relations avec les médias")
                        .build(),
                FamilleProfessionnelleEntity.builder()
                        .famille("Logistique et Moyens Généraux")
                        .description("Famille regroupant les métiers liés à la gestion du patrimoine, de la logistique et de l'approvisionnement")
                        .build(),
                FamilleProfessionnelleEntity.builder()
                        .famille("Études et Planification")
                        .description("Famille regroupant les métiers liés à la planification stratégique, aux études et à l'évaluation des politiques publiques")
                        .build()
        );

        familleProfessionnelleRepository.saveAll(familles);
        System.out.println("Seeded FamilleProfessionnelle entries successfully.");
    }

    @Override
    public void clear() {
        familleProfessionnelleRepository.deleteAll();
        System.out.println("Cleared FamilleProfessionnelle data successfully.");
    }
}
