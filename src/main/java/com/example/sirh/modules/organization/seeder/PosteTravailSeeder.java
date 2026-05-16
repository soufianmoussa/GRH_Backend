package com.example.sirh.modules.organization.seeder;

import com.example.sirh.modules.reference.entity.EmploiEntity;
import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import com.example.sirh.modules.organization.entity.PosteTravail;
import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import com.example.sirh.modules.reference.repository.EmploiRepository;
import com.example.sirh.modules.reference.repository.FamilleEmploiRepository;
import com.example.sirh.modules.organization.repository.PosteTravailRepository;
import com.example.sirh.modules.reference.repository.FamilleProfessionnelleRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PosteTravailSeeder implements DataSeeder {

    private final PosteTravailRepository posteTravailRepository;
    private final FamilleProfessionnelleRepository familleProfessionnelleRepository;
    private final FamilleEmploiRepository familleEmploiRepository;
    private final EmploiRepository emploiRepository;

    @Override
    public String getComponentName() {
        return "postes-travail";
    }

    @Override
    public void seed() {
        // Fetch existing data for relationships
        List<FamilleProfessionnelleEntity> famillesPros = familleProfessionnelleRepository.findAll();
        List<FamilleEmploiEntity> famillesEmplois = familleEmploiRepository.findAll();
        List<EmploiEntity> emplois = emploiRepository.findAll();

        if (famillesPros.isEmpty() || famillesEmplois.isEmpty() || emplois.isEmpty()) {
            System.err.println("Required dependencies (FamilleProfessionnelle, FamilleEmploi, or Emploi) are missing. Please seed them first.");
            return;
        }

        // --- Sample Postes de Travail ---
        List<PosteTravail> postes = List.of(
                new PosteTravail(null, "Responsable Dveloppement Logiciel", "Poste ddi au pilotage des projets de dveloppement et  l'encadrement technique", famillesPros.get(1), famillesEmplois.get(2), emplois.get(4), null),
                new PosteTravail(null, "Administrateur SI & Infrastructure", "Poste en charge de la maintenance des serveurs et de la scurit rseau", famillesPros.get(1), famillesEmplois.get(2), emplois.get(5), null),
                new PosteTravail(null, "Chef de Service Recrutement", "Poste de gestion des processus d'embauche et de la marque employeur", famillesPros.get(2), famillesEmplois.get(3), emplois.get(7), null),
                new PosteTravail(null, "Charg de la Paie et Social", "Poste focalis sur l'dition des bulletins de paie et les dclarations", famillesPros.get(2), famillesEmplois.get(3), emplois.get(8), null),
                new PosteTravail(null, "Contrleur Financier Senior", "Poste ddi au suivi budgtaire et  l'analyse de performance", famillesPros.get(3), famillesEmplois.get(4), emplois.get(9), null)
        );

        posteTravailRepository.saveAll(postes);
        System.out.println("Seeded " + postes.size() + " PosteTravail entries successfully.");
    }

    @Override
    public void clear() {
        posteTravailRepository.deleteAll();
        System.out.println("Cleared PosteTravail data successfully.");
    }
}
