package com.example.sirh.modules.agent.seeder;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import com.example.sirh.modules.agent.enums.SituationFamiliale;

@Component
@RequiredArgsConstructor
public class AgentSeeder implements DataSeeder {

    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "agents";
    }

    @Override
    public void seed() {
        List<Agent> agents = List.of(
                new Agent(null, "M12345", LocalDate.of(2023, 1, 15), 0, "ALAMI", "Ahmed", "M", null, LocalDate.of(1985, 5, 10), "العلمي", "أحمد", "AB123456", "PPR001", "123 Rue de la Marche", "10000", "Rabat"),
                new Agent(null, "M67890", LocalDate.of(2023, 2, 20), 2, "BENANI", "Sara", "F", null, LocalDate.of(1990, 8, 22), "بناني", "سارة", "CD654321", "PPR002", "45 Avenue Hassan II", "20000", "Casablanca"),
                new Agent(null, "M11223", LocalDate.of(2023, 3, 10), 1, "IDRISSI", "Omar", "M", null, LocalDate.of(1988, 3, 15), "إدريسي", "عمر", "EF112233", "PPR003", "Boulevard Mohammed V", "40000", "Marrakech"),
                new Agent(null, "M44556", LocalDate.of(2023, 4, 5), 3, "TAZI", "Fatima", "F", null, LocalDate.of(1992, 11, 30), "تازي", "فاطمة", "GH445566", "PPR004", "Rue de la Victoire", "30000", "Fès"),
                new Agent(null, "M77889", LocalDate.of(2023, 5, 12), 0, "EL AMRANI", "Youssef", "M", null, LocalDate.of(1995, 1, 5), "العمراني", "يوسف", "IJ778899", "PPR005", "Avenue des FAR", "90000", "Tanger"),
                new Agent(null, "M88990", LocalDate.of(2023, 6, 1), 0, "NACIRI", "Khalid", "M", null, LocalDate.of(1992, 4, 10), "الناصري", "خالد", "K889900", "PPR006", "Avenue Zerktouni", "20000", "Casablanca"),
                new Agent(null, "M99001", LocalDate.of(2023, 7, 10), 0, "BOUKHLIF", "Salma", "F", null, LocalDate.of(1994, 9, 21), "بوخليف", "سلمى", "L990011", "PPR007", "Rue des ecoles", "10000", "Rabat"),
                new Agent(null, "M10012", LocalDate.of(2023, 8, 15), 0, "JABRI", "Hassan", "M", null, LocalDate.of(1987, 12, 5), "جابري", "حسن", "M100122", "PPR008", "Quartier Industriel", "40000", "Marrakech"),
                new Agent(null, "M11023", LocalDate.of(2023, 9, 1), 0, "BOUZID", "Amine", "M", null, LocalDate.of(1996, 2, 28), "بوزيد", "أمين", "N110233", "PPR009", "Boulevard d'Anfa", "20000", "Casablanca"),
                new Agent(null, "M12034", LocalDate.of(2023, 10, 5), 0, "CHRAIBI", "Meryem", "F", null, LocalDate.of(1993, 7, 14), "شرايبي", "مريم", "O120344", "PPR010", "Rue Ibn Sina", "10000", "Rabat")
        );

        agentRepository.saveAll(agents);
        System.out.println("Seeded " + agents.size() + " Agent entries successfully.");
    }

    @Override
    public void clear() {
        safeClear(agentRepository);
    }
}
