package com.example.sirh.seeder.gestionOrganisationelle;

import com.example.sirh.entity.activitespostes.PosteTravail;
import com.example.sirh.entity.gestionOrganisationelle.FonctionEntity;
import com.example.sirh.entity.gestionOrganisationelle.PosteEntity;
import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
import com.example.sirh.repository.activitespostes.PosteTravailRepository;
import com.example.sirh.repository.gestionOrganisationelle.FonctionRepository;
import com.example.sirh.repository.gestionOrganisationelle.PosteRepository;
import com.example.sirh.repository.gestionOrganisationelle.UniteStructurelleRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PosteSeeder implements DataSeeder {

    private final PosteRepository posteRepository;
    private final UniteStructurelleRepository uniteStructurelleRepository;
    private final FonctionRepository fonctionRepository;
    private final PosteTravailRepository posteTravailRepository;

    @Override
    public String getComponentName() {
        return "postes";
    }

    @Override
    public void seed() {
        List<UniteStructurelleEntity> unites = uniteStructurelleRepository.findAll();
        List<FonctionEntity> fonctions = fonctionRepository.findAll();
        List<PosteTravail> postesTravail = posteTravailRepository.findAll();

        if (unites.isEmpty() || fonctions.isEmpty() || postesTravail.isEmpty()) {
            System.err.println("Required dependencies (UniteStructurelle, Fonction, or PosteTravail) are missing. Please seed them first.");
            return;
        }

        List<PosteEntity> postes = List.of(
                PosteEntity.builder()
                        .codeCourt("P-DG")
                        .libelleDuPoste("Poste de Directeur Général")
                        .dateCreation(LocalDate.of(2020, 1, 1))
                        .uniteStructurelle(unites.get(0))
                        .fonction(fonctions.get(0))
                        .posteTravail(postesTravail.get(0))
                        .build(),
                PosteEntity.builder()
                        .codeCourt("P-DEV-FS")
                        .libelleDuPoste("Développeur Fullstack")
                        .dateCreation(LocalDate.of(2022, 1, 1))
                        .uniteStructurelle(unites.get(5)) // DIR-SI
                        .fonction(fonctions.get(4)) // Expert Métier
                        .posteTravail(postesTravail.get(0))
                        .build(),
                PosteEntity.builder()
                        .codeCourt("P-ADM-SI")
                        .libelleDuPoste("Administrateur Systèmes")
                        .dateCreation(LocalDate.of(2022, 1, 1))
                        .uniteStructurelle(unites.get(5)) // DIR-SI
                        .fonction(fonctions.get(4)) // Expert Métier
                        .posteTravail(postesTravail.get(1))
                        .build(),
                PosteEntity.builder()
                        .codeCourt("P-CHEF-PAIE")
                        .libelleDuPoste("Chef de Service Paie")
                        .dateCreation(LocalDate.of(2021, 1, 1))
                        .uniteStructurelle(unites.get(2)) // SRV-PA
                        .fonction(fonctions.get(2)) // Chef de Service
                        .posteTravail(postesTravail.get(3))
                        .build(),
                PosteEntity.builder()
                        .codeCourt("P-CHEF-RH")
                        .libelleDuPoste("Chef de Division RH")
                        .dateCreation(LocalDate.of(2020, 1, 1))
                        .uniteStructurelle(unites.get(1)) // DIV-RH
                        .fonction(fonctions.get(1)) // Chef de Division
                        .posteTravail(postesTravail.get(0))
                        .build(),
                PosteEntity.builder()
                        .codeCourt("P-DIR-FIN")
                        .libelleDuPoste("Directeur Financier")
                        .dateCreation(LocalDate.of(2020, 1, 1))
                        .uniteStructurelle(unites.get(3)) // DIR-FIN
                        .fonction(fonctions.get(0)) // Directeur
                        .posteTravail(postesTravail.get(0))
                        .build(),
                PosteEntity.builder()
                        .codeCourt("P-CHEF-CPT")
                        .libelleDuPoste("Chef de Division Comptabilité")
                        .dateCreation(LocalDate.of(2020, 1, 1))
                        .uniteStructurelle(unites.get(4)) // DIV-CPT
                        .fonction(fonctions.get(1)) // Chef de Division
                        .posteTravail(postesTravail.get(1))
                        .build(),
                PosteEntity.builder()
                        .codeCourt("P-DEV-FRONT")
                        .libelleDuPoste("Développeur Frontend")
                        .dateCreation(LocalDate.of(2022, 1, 1))
                        .uniteStructurelle(unites.get(5)) // DIR-SI
                        .fonction(fonctions.get(4)) // Expert Métier
                        .posteTravail(postesTravail.get(0))
                        .build(),
                PosteEntity.builder()
                        .codeCourt("P-ASST-DG")
                        .libelleDuPoste("Assistante de Direction")
                        .dateCreation(LocalDate.of(2021, 1, 1))
                        .uniteStructurelle(unites.get(0)) // DIR-DG
                        .fonction(fonctions.get(4)) // Expert Métier
                        .posteTravail(postesTravail.get(2))
                        .build(),
                PosteEntity.builder()
                        .codeCourt("P-GEST-RH")
                        .libelleDuPoste("Gestionnaire RH")
                        .dateCreation(LocalDate.of(2021, 5, 1))
                        .uniteStructurelle(unites.get(1)) // DIV-RH
                        .fonction(fonctions.get(4)) // Expert Métier
                        .posteTravail(postesTravail.get(1))
                        .build()
        );

        posteRepository.saveAll(postes);
        System.out.println("Seeded " + postes.size() + " Poste entries successfully.");
    }

    @Override
    public void clear() {
        posteRepository.deleteAll();
        System.out.println("Cleared Poste data successfully.");
    }
}
