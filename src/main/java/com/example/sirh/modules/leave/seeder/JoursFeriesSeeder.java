package com.example.sirh.modules.leave.seeder;

import com.example.sirh.modules.leave.entity.JourFerie;
import com.example.sirh.modules.leave.repository.JourFerieRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JoursFeriesSeeder implements DataSeeder {

    private final JourFerieRepository repository;

    @Override
    public String getComponentName() {
        return "jours-feries";
    }

    @Override
    public void seed() {
        if (repository.count() > 0) {
            System.out.println("JoursFeries already seeded.");
            return;
        }

        List<JourFerie> joursFeries = List.of(
                // 2025 Fixed
                JourFerie.builder().date(LocalDate.of(2025, 1, 1)).label("Jour de l'An").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 1, 11)).label("Manifeste de l'Indépendance").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 5, 1)).label("Fête du Travail").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 7, 30)).label("Fête du Trône").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 8, 14)).label("Journée Oued Ed-Dahab").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 8, 20)).label("Révolution du Roi et du Peuple").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 8, 21)).label("Fête de la Jeunesse").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 11, 6)).label("Marche Verte").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 11, 18)).label("Fête de l'Indépendance").type("NATIONAL").recurring(true).countryCode("MA").build(),
                // 2025 Religious
                JourFerie.builder().date(LocalDate.of(2025, 3, 30)).label("Aïd al-Fitr").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 3, 31)).label("Aïd al-Fitr (2e jour)").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 6, 6)).label("Aïd al-Adha").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 6, 7)).label("Aïd al-Adha (2e jour)").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 6, 27)).label("1er Moharram").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 9, 5)).label("Aïd al-Mawlid").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2025, 9, 6)).label("Aïd al-Mawlid (2e jour)").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                // 2026 Fixed
                JourFerie.builder().date(LocalDate.of(2026, 1, 1)).label("Jour de l'An").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 1, 11)).label("Manifeste de l'Indépendance").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 5, 1)).label("Fête du Travail").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 7, 30)).label("Fête du Trône").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 8, 14)).label("Journée Oued Ed-Dahab").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 8, 20)).label("Révolution du Roi et du Peuple").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 8, 21)).label("Fête de la Jeunesse").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 11, 6)).label("Marche Verte").type("NATIONAL").recurring(true).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 11, 18)).label("Fête de l'Indépendance").type("NATIONAL").recurring(true).countryCode("MA").build(),
                // 2026 Religious
                JourFerie.builder().date(LocalDate.of(2026, 3, 20)).label("Aïd al-Fitr").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 3, 21)).label("Aïd al-Fitr (2e jour)").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 5, 27)).label("Aïd al-Adha").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 5, 28)).label("Aïd al-Adha (2e jour)").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 6, 17)).label("1er Moharram").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 8, 25)).label("Aïd al-Mawlid").type("RELIGIEUX").recurring(false).countryCode("MA").build(),
                JourFerie.builder().date(LocalDate.of(2026, 8, 26)).label("Aïd al-Mawlid (2e jour)").type("RELIGIEUX").recurring(false).countryCode("MA").build()
        );

        repository.saveAll(joursFeries);
        System.out.println("Seeded " + joursFeries.size() + " JoursFeries successfully.");
    }

    @Override
    public void clear() {
        safeClear(repository);
    }
}
