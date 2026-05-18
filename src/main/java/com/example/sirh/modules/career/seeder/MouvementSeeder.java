package com.example.sirh.modules.career.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.entity.Mouvement;
import com.example.sirh.modules.career.enums.TypeActe;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.career.repository.MouvementRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MouvementSeeder implements DataSeeder {

    private final MouvementRepository mouvementRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "mouvements";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) return;

        Agent agent1 = agents.get(0);
        Agent agent2 = agents.size() > 1 ? agents.get(1) : agent1;
        Agent agent3 = agents.size() > 2 ? agents.get(2) : agent1;

        LocalDate today = LocalDate.now();
        LocalDate future = today.plusDays(30);
        LocalDate past = today.minusDays(30);

        List<Mouvement> allMouvements = List.of(
                // Agent 1: DT, MD, RT
                new Mouvement(null, agent1, today, "Détachement auprès du Ministère de tutelle", TypeActe.DT, future, false),
                new Mouvement(null, agent1, past, "Détachement associatif/syndical", TypeActe.DT, today, false),
                new Mouvement(null, agent1, today, "Disponibilité pour convenances personnelles", TypeActe.MD, future, false),
                new Mouvement(null, agent1, past, "Disponibilité pour élever un enfant de moins de 8 ans", TypeActe.MD, today, false),
                new Mouvement(null, agent1, today, "Réintégration anticipée suite à la fin du détachement", TypeActe.RT, future, false),
                new Mouvement(null, agent1, past, "Réintégration après disponibilité", TypeActe.RT, today, true),

                // Agent 2: RA, AD, ST
                new Mouvement(null, agent2, today, "Démission volontaire acceptée", TypeActe.RA, future, false),
                new Mouvement(null, agent2, past, "Révocation suite au conseil de discipline", TypeActe.RA, today, false),
                new Mouvement(null, agent2, today.minusDays(10), "Mise à la retraite anticipée", TypeActe.RA, today.plusDays(10), false),
                new Mouvement(null, agent2, today, "Prise en charge suite à mutation inter-régionale", TypeActe.AD, future, false),
                new Mouvement(null, agent2, past, "Affectation première par voie de concours", TypeActe.AD, today, false),
                new Mouvement(null, agent2, today.minusDays(5), "Recrutement direct sur titre", TypeActe.AD, today.plusDays(5), false),
                new Mouvement(null, agent2, today, "Formation de perfectionnement en management", TypeActe.ST, future, false),

                // Agent 3: ST, SP, SA
                new Mouvement(null, agent3, past, "Stage technique d'intégration SI", TypeActe.ST, today, false),
                new Mouvement(null, agent3, today.minusDays(15), "Formation internationale de leadership", TypeActe.ST, today.plusDays(15), false),
                new Mouvement(null, agent3, today, "Suspension par mesure conservatoire (enquête en cours)", TypeActe.SP, future, false),
                new Mouvement(null, agent3, past, "Suspension pour faute grave en attente de jugement", TypeActe.SP, today, false),
                new Mouvement(null, agent3, today, "Avertissement écrit justifié", TypeActe.SA, future, false),
                new Mouvement(null, agent3, past, "Blâme", TypeActe.SA, today, false),
                new Mouvement(null, agent3, today.minusDays(20), "Mise à pied disciplinaire de 3 jours sans solde", TypeActe.SA, today.plusDays(20), true)
        );

        mouvementRepository.saveAll(allMouvements);
        System.out.println("Seeded " + allMouvements.size() + " static Mouvements successfully.");
    }

    @Override
    public void clear() {
        mouvementRepository.deleteAll();
        System.out.println("Cleared Mouvements successfully.");
    }
}
