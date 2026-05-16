package com.example.sirh.modules.leave.seeder;

import com.example.sirh.modules.leave.entity.CongeAbsence;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.repository.CongeAbsenceRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GestionDesAbsencesSeeder implements DataSeeder {

    private final CongeAbsenceRepository congeAbsenceRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "gestion-absences";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();

        if (agents.size() < 3) {
            System.err.println("Required dependencies are missing to seed GestionDesAbsences. Make sure you have at least 3 agents.");
            return;
        }

        List<CongeAbsence> absences = List.of(
                // Agent 1
                new CongeAbsence(null, agents.get(0).getMatricule(), LocalDate.of(2023, 1, 10), LocalDate.of(2023, 1, 12), 2, "Maladie"),
                new CongeAbsence(null, agents.get(0).getMatricule(), LocalDate.of(2023, 5, 20), LocalDate.of(2023, 5, 25), 5, "Congé Sans Solde"),
                new CongeAbsence(null, agents.get(0).getMatricule(), LocalDate.of(2023, 9, 1), LocalDate.of(2023, 9, 1), 1, "Événement Familial"),

                // Agent 2
                new CongeAbsence(null, agents.get(1).getMatricule(), LocalDate.of(2023, 2, 14), LocalDate.of(2023, 2, 16), 2, "Maladie"),
                new CongeAbsence(null, agents.get(1).getMatricule(), LocalDate.of(2023, 6, 10), LocalDate.of(2023, 6, 10), 1, "Absence Injustifiée"),
                new CongeAbsence(null, agents.get(1).getMatricule(), LocalDate.of(2023, 11, 2), LocalDate.of(2023, 11, 5), 3, "Événement Familial"),

                // Agent 3
                new CongeAbsence(null, agents.get(2).getMatricule(), LocalDate.of(2023, 3, 5), LocalDate.of(2023, 3, 10), 5, "Maladie"),
                new CongeAbsence(null, agents.get(2).getMatricule(), LocalDate.of(2023, 8, 15), LocalDate.of(2023, 8, 20), 5, "Congé Sans Solde"),
                new CongeAbsence(null, agents.get(2).getMatricule(), LocalDate.of(2023, 12, 24), LocalDate.of(2023, 12, 25), 2, "Événement Familial")
        );

        congeAbsenceRepository.saveAll(absences);
        System.out.println("Seeded " + absences.size() + " CongeAbsences successfully.");
    }

    @Override
    public void clear() {
        safeClear(congeAbsenceRepository);
    }
}
