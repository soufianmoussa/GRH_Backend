package com.example.sirh.modules.agent.seeder;

import com.example.sirh.modules.agent.entity.ServiceAnterieurEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.ServiceAnterieurRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ServiceAnterieurSeeder implements DataSeeder {

    private final ServiceAnterieurRepository serviceAnterieurRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "services_anterieurs";
    }

    @Override
    public void seed() {
        if (serviceAnterieurRepository.count() > 0) {
            return;
        }

        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            throw new RuntimeException("No agents found for seeding services anterieurs");
        }

        Agent a1 = agents.get(0 % agents.size());
        Agent a2 = agents.get(1 % agents.size());
        Agent a3 = agents.get(2 % agents.size());
        Agent a4 = agents.get(3 % agents.size());
        Agent a5 = agents.get(4 % agents.size());
        Agent a6 = agents.get(5 % agents.size());
        Agent a7 = agents.get(6 % agents.size());
        Agent a8 = agents.get(7 % agents.size());
        Agent a9 = agents.get(8 % agents.size());
        Agent a10 = agents.get(9 % agents.size());
        Agent a11 = agents.get(10 % agents.size());
        Agent a12 = agents.get(11 % agents.size());
        Agent a13 = agents.get(12 % agents.size());
        Agent a14 = agents.get(13 % agents.size());
        Agent a15 = agents.get(14 % agents.size());

        List<ServiceAnterieurEntity> records = List.of(
                new ServiceAnterieurEntity(null, a1, LocalDate.of(2005, 1, 1), LocalDate.of(2009, 12, 31), "Rabat", "MAR", "Secteur Privé", "CDI", "X", "Technicien"),
                new ServiceAnterieurEntity(null, a2, LocalDate.of(2010, 5, 10), LocalDate.of(2017, 12, 31), "Casablanca", "MAR", "Fonction Publique", "Titulaire", "X", "Ingénieur"),
                new ServiceAnterieurEntity(null, a3, LocalDate.of(2012, 9, 1), LocalDate.of(2015, 8, 31), "Tanger", "MAR", "Secteur Privé", "CDD", ".", "Agent administratif"),
                new ServiceAnterieurEntity(null, a4, LocalDate.of(2008, 3, 15), LocalDate.of(2011, 6, 30), "Marrakech", "MAR", "Secteur Public", "Contractuel", "X", "Analyste"),
                new ServiceAnterieurEntity(null, a5, LocalDate.of(2015, 1, 1), LocalDate.of(2018, 12, 31), "Agadir", "MAR", "Secteur Privé", "CDI", "X", "Comptable"),
                new ServiceAnterieurEntity(null, a6, LocalDate.of(2002, 6, 1), LocalDate.of(2007, 5, 31), "Fès", "MAR", "Fonction Publique", "Titulaire", "X", "Administrateur"),
                new ServiceAnterieurEntity(null, a7, LocalDate.of(2013, 2, 1), LocalDate.of(2014, 12, 31), "Meknès", "MAR", "Secteur Privé", "CDD", ".", "Développeur"),
                new ServiceAnterieurEntity(null, a8, LocalDate.of(2009, 10, 1), LocalDate.of(2015, 9, 30), "Oujda", "MAR", "Secteur Public", "Titulaire", "X", "Cadre RH"),
                new ServiceAnterieurEntity(null, a9, LocalDate.of(2016, 4, 1), LocalDate.of(2019, 3, 31), "Kénitra", "MAR", "Secteur Privé", "CDI", "X", "Consultant"),
                new ServiceAnterieurEntity(null, a10, LocalDate.of(2011, 7, 1), LocalDate.of(2018, 6, 30), "Tétouan", "MAR", "Secteur Privé", "Titulaire", "X", "Chef de projet"),
                new ServiceAnterieurEntity(null, a11, LocalDate.of(2004, 1, 1), LocalDate.of(2006, 12, 31), "Safı", "MAR", "Secteur Public", "Contractuel", "X", "Technicien"),
                new ServiceAnterieurEntity(null, a12, LocalDate.of(2017, 9, 1), LocalDate.of(2020, 8, 31), "El Jadida", "MAR", "Secteur Privé", "CDD", ".", "Assistant"),
                new ServiceAnterieurEntity(null, a13, LocalDate.of(2006, 5, 1), LocalDate.of(2012, 4, 30), "Nador", "MAR", "Secteur Privé", "CDI", "X", "Responsable"),
                new ServiceAnterieurEntity(null, a14, LocalDate.of(2014, 11, 1), LocalDate.of(2022, 10, 31), "Béni Mellal", "MAR", "Fonction Publique", "Titulaire", "X", "Ingénieur d'État"),
                new ServiceAnterieurEntity(null, a15, LocalDate.of(2018, 1, 1), LocalDate.of(2023, 12, 31), "Settat", "MAR", "Secteur Privé", "CDI", "X", "Expert Technique")
        );

        serviceAnterieurRepository.saveAll(records);
        System.out.println("Seeded " + records.size() + " Services Anterieurs successfully.");
    }

    @Override
    public void clear() {
        safeClear(serviceAnterieurRepository);
    }
}
