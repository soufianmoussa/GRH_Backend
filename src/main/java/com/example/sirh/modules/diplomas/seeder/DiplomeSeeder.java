package com.example.sirh.modules.diplomas.seeder;

import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.diplomas.repository.DiplomeRepository;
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

    @Override
    public String getComponentName() {
        return "diplomes";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();

        if (agents.size() < 10) {
            System.err.println("Required dependencies are missing to seed Diplomes. Make sure you have at least 10 agents.");
            return;
        }

        String[] niveaux = {"Licence", "Master", "Doctorat", "Diplôme d'Ingénieur d'État"};
        String[] etablissements = {"Université Mohammed V", "ENSIAS", "EMI", "INPT"};
        String[] specialites = {"Informatique", "Génie Logiciel", "Réseaux et Télécommunications", "Cybersécurité"};

        List<DiplomeEntity> diplomes = List.of(
                buildDiplome(agents.get(0), niveaux[0], etablissements[0], specialites[0], 2015, 6, 15, "Bien", "14.50"),
                buildDiplome(agents.get(1), niveaux[1], etablissements[1], specialites[1], 2016, 7, 20, "Très Bien", "16.00"),
                buildDiplome(agents.get(2), niveaux[2], etablissements[2], specialites[2], 2012, 6, 10, "Assez Bien", "12.50"),
                buildDiplome(agents.get(3), niveaux[3], etablissements[3], specialites[3], 2018, 5, 25, "Bien", "15.20"),
                buildDiplome(agents.get(4), niveaux[0], etablissements[1], specialites[2], 2020, 6, 30, "Passable", "10.50"),
                buildDiplome(agents.get(5), niveaux[1], etablissements[2], specialites[3], 2014, 7, 10, "Très Bien", "17.00"),
                buildDiplome(agents.get(6), niveaux[2], etablissements[3], specialites[0], 2013, 8, 15, "Bien", "14.00"),
                buildDiplome(agents.get(7), niveaux[3], etablissements[0], specialites[1], 2011, 6, 12, "Assez Bien", "13.00"),
                buildDiplome(agents.get(8), niveaux[0], etablissements[1], specialites[2], 2019, 7, 22, "Bien", "15.80"),
                buildDiplome(agents.get(9), niveaux[1], etablissements[2], specialites[3], 2021, 6, 5, "Très Bien", "16.50")
        );

        diplomeRepository.saveAll(diplomes);
        System.out.println("Seeded " + diplomes.size() + " Diplomes successfully.");
    }

    private DiplomeEntity buildDiplome(Agent agent, String niveau, String etablissement, String specialite,
                                       int year, int month, int day, String mention, String moyenne) {
        return DiplomeEntity.builder()
                .agent(agent)
                .niveau(niveau)
                .etablissement(etablissement)
                .specialite(specialite)
                .dateObtention(LocalDate.of(year, month, day))
                .mention(mention)
                .moyenne(new BigDecimal(moyenne))
                .codePays("MA")
                .build();
    }

    @Override
    public void clear() {
        safeClear(diplomeRepository);
    }
}
