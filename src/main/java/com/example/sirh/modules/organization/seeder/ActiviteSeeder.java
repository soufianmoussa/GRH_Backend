package com.example.sirh.modules.organization.seeder;

import com.example.sirh.modules.organization.entity.Activite;
import com.example.sirh.modules.organization.entity.PosteTravail;
import com.example.sirh.modules.organization.repository.ActiviteRepository;
import com.example.sirh.modules.organization.repository.PosteTravailRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ActiviteSeeder implements DataSeeder {

    private final ActiviteRepository activiteRepository;
    private final PosteTravailRepository posteTravailRepository;

    @Override
    public String getComponentName() {
        return "activites";
    }

    @Override
    public void seed() {
        List<PosteTravail> postes = posteTravailRepository.findAll();

        if (postes.isEmpty()) {
            System.err.println("Required dependency (PosteTravail) is missing. Please seed it first.");
            return;
        }

        PosteTravail devPoste = postes.get(0);
        PosteTravail adminPoste = postes.get(1);

        List<Activite> activites = List.of(
                // Activités pour le Poste de Développement
                Activite.builder()
                        .designationObjet("Conception technique")
                        .description("Rédaction des documents de conception et choix d'architecture")
                        .ordreAffichage(1)
                        .posteTravail(devPoste)
                        .build(),
                Activite.builder()
                        .designationObjet("Développement Frontend")
                        .description("Implémentation des interfaces avec Angular")
                        .ordreAffichage(2)
                        .posteTravail(devPoste)
                        .build(),
                Activite.builder()
                        .designationObjet("Développement Backend")
                        .description("Implémentation des APIs avec Spring Boot")
                        .ordreAffichage(3)
                        .posteTravail(devPoste)
                        .build(),

                // Activités pour le Poste d'Administrateur SI
                Activite.builder()
                        .designationObjet("Maintenance Serveurs")
                        .description("Surveillance et mise à jour des serveurs de production")
                        .ordreAffichage(1)
                        .posteTravail(adminPoste)
                        .build(),
                Activite.builder()
                        .designationObjet("Gestion de la Sécurité")
                        .description("Audit des logs et configuration des firewalls")
                        .ordreAffichage(2)
                        .posteTravail(adminPoste)
                        .build()
        );

        activiteRepository.saveAll(activites);
        System.out.println("Seeded " + activites.size() + " Activite entries successfully.");
    }

    @Override
    public void clear() {
        activiteRepository.deleteAll();
        System.out.println("Cleared Activite data successfully.");
    }
}
