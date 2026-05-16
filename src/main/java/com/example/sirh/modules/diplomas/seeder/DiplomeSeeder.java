package com.example.sirh.modules.diplomas.seeder;

import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import com.example.sirh.modules.diplomas.entity.EtablissementEntity;
import com.example.sirh.modules.diplomas.entity.NiveauDiplomeEntity;
import com.example.sirh.modules.diplomas.entity.SpecialiteEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.diplomas.repository.DiplomeRepository;
import com.example.sirh.modules.diplomas.repository.EtablissementRepository;
import com.example.sirh.modules.diplomas.repository.NiveauDiplomeRepository;
import com.example.sirh.modules.diplomas.repository.SpecialiteRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DiplomeSeeder implements DataSeeder {

    private final DiplomeRepository diplomeRepository;
    private final AgentRepository agentRepository;
    private final NiveauDiplomeRepository niveauDiplomeRepository;
    private final EtablissementRepository etablissementRepository;
    private final SpecialiteRepository specialiteRepository;

    @Override
    public String getComponentName() {
        return "diplomes";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();
        List<NiveauDiplomeEntity> niveaux = niveauDiplomeRepository.findAll();
        List<EtablissementEntity> etabs = etablissementRepository.findAll();
        List<SpecialiteEntity> specialites = specialiteRepository.findAll();

        if (agents.size() < 10 || niveaux.isEmpty() || etabs.isEmpty() || specialites.isEmpty()) {
            System.err.println("Required dependencies are missing to seed Diplomes. Make sure you have at least 10 agents.");
            return;
        }

        List<DiplomeEntity> diplomes = List.of(
                DiplomeEntity.builder()
                        .agent(agents.get(0))
                        .niveau(niveaux.get(0))
                        .etablissement(etabs.get(0))
                        .specialite(specialites.get(0))
                        .dateObtention(LocalDate.of(2015, 6, 15))
                        .mention("Bien")
                        .moyenne(new BigDecimal("14.50"))
                        .codePays("MA")
                        .build(),
                DiplomeEntity.builder()
                        .agent(agents.get(1))
                        .niveau(niveaux.get(1))
                        .etablissement(etabs.get(1))
                        .specialite(specialites.get(1))
                        .dateObtention(LocalDate.of(2016, 7, 20))
                        .mention("Très Bien")
                        .moyenne(new BigDecimal("16.00"))
                        .codePays("MA")
                        .build(),
                DiplomeEntity.builder()
                        .agent(agents.get(2))
                        .niveau(niveaux.get(2))
                        .etablissement(etabs.get(2))
                        .specialite(specialites.get(2))
                        .dateObtention(LocalDate.of(2012, 6, 10))
                        .mention("Assez Bien")
                        .moyenne(new BigDecimal("12.50"))
                        .codePays("MA")
                        .build(),
                DiplomeEntity.builder()
                        .agent(agents.get(3))
                        .niveau(niveaux.get(3))
                        .etablissement(etabs.get(3))
                        .specialite(specialites.get(3))
                        .dateObtention(LocalDate.of(2018, 5, 25))
                        .mention("Bien")
                        .moyenne(new BigDecimal("15.20"))
                        .codePays("MA")
                        .build(),
                DiplomeEntity.builder()
                        .agent(agents.get(4))
                        .niveau(niveaux.get(0))
                        .etablissement(etabs.get(1))
                        .specialite(specialites.get(2))
                        .dateObtention(LocalDate.of(2020, 6, 30))
                        .mention("Passable")
                        .moyenne(new BigDecimal("10.50"))
                        .codePays("MA")
                        .build(),
                DiplomeEntity.builder()
                        .agent(agents.get(5))
                        .niveau(niveaux.get(1))
                        .etablissement(etabs.get(2))
                        .specialite(specialites.get(3))
                        .dateObtention(LocalDate.of(2014, 7, 10))
                        .mention("Très Bien")
                        .moyenne(new BigDecimal("17.00"))
                        .codePays("MA")
                        .build(),
                DiplomeEntity.builder()
                        .agent(agents.get(6))
                        .niveau(niveaux.get(2))
                        .etablissement(etabs.get(3))
                        .specialite(specialites.get(0))
                        .dateObtention(LocalDate.of(2013, 8, 15))
                        .mention("Bien")
                        .moyenne(new BigDecimal("14.00"))
                        .codePays("MA")
                        .build(),
                DiplomeEntity.builder()
                        .agent(agents.get(7))
                        .niveau(niveaux.get(3))
                        .etablissement(etabs.get(0))
                        .specialite(specialites.get(1))
                        .dateObtention(LocalDate.of(2011, 6, 12))
                        .mention("Assez Bien")
                        .moyenne(new BigDecimal("13.00"))
                        .codePays("MA")
                        .build(),
                DiplomeEntity.builder()
                        .agent(agents.get(8))
                        .niveau(niveaux.get(0))
                        .etablissement(etabs.get(1))
                        .specialite(specialites.get(2))
                        .dateObtention(LocalDate.of(2019, 7, 22))
                        .mention("Bien")
                        .moyenne(new BigDecimal("15.80"))
                        .codePays("MA")
                        .build(),
                DiplomeEntity.builder()
                        .agent(agents.get(9))
                        .niveau(niveaux.get(1))
                        .etablissement(etabs.get(2))
                        .specialite(specialites.get(3))
                        .dateObtention(LocalDate.of(2021, 6, 5))
                        .mention("Très Bien")
                        .moyenne(new BigDecimal("16.50"))
                        .codePays("MA")
                        .build()
        );

        diplomeRepository.saveAll(diplomes);
        System.out.println("Seeded " + diplomes.size() + " Diplomes successfully.");
    }

    @Override
    public void clear() {
        safeClear(diplomeRepository);
    }
}
