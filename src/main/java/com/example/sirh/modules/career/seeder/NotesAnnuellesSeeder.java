package com.example.sirh.modules.career.seeder;

import com.example.sirh.modules.career.entity.NoteAnnuelleEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.repository.NoteAnnuelleRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NotesAnnuellesSeeder implements DataSeeder {

    private final NoteAnnuelleRepository noteAnnuelleRepository;
    private final AgentRepository agentRepository;

    @Override
    public String getComponentName() {
        return "notes-annuelles";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();

        if (agents.size() < 3) {
            System.err.println("Required dependencies are missing to seed NotesAnnuelles. Make sure you have at least 3 agents.");
            return;
        }

        List<NoteAnnuelleEntity> notes = List.of(
                // Agent 1
                NoteAnnuelleEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .dateDebut(LocalDate.of(2021, 1, 1))
                        .dateFin(LocalDate.of(2021, 12, 31))
                        .noteCP(15).noteEP(14).noteComport(16).build(),
                NoteAnnuelleEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .dateDebut(LocalDate.of(2022, 1, 1))
                        .dateFin(LocalDate.of(2022, 12, 31))
                        .noteCP(16).noteEP(15).noteComport(17).build(),
                NoteAnnuelleEntity.builder()
                        .matricule(agents.get(0).getMatricule())
                        .dateDebut(LocalDate.of(2023, 1, 1))
                        .dateFin(LocalDate.of(2023, 12, 31))
                        .noteCP(17).noteEP(16).noteComport(18).build(),

                // Agent 2
                NoteAnnuelleEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .dateDebut(LocalDate.of(2021, 1, 1))
                        .dateFin(LocalDate.of(2021, 12, 31))
                        .noteCP(14).noteEP(13).noteComport(15).build(),
                NoteAnnuelleEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .dateDebut(LocalDate.of(2022, 1, 1))
                        .dateFin(LocalDate.of(2022, 12, 31))
                        .noteCP(15).noteEP(14).noteComport(15).build(),
                NoteAnnuelleEntity.builder()
                        .matricule(agents.get(1).getMatricule())
                        .dateDebut(LocalDate.of(2023, 1, 1))
                        .dateFin(LocalDate.of(2023, 12, 31))
                        .noteCP(16).noteEP(15).noteComport(16).build(),

                // Agent 3
                NoteAnnuelleEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .dateDebut(LocalDate.of(2021, 1, 1))
                        .dateFin(LocalDate.of(2021, 12, 31))
                        .noteCP(18).noteEP(17).noteComport(18).build(),
                NoteAnnuelleEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .dateDebut(LocalDate.of(2022, 1, 1))
                        .dateFin(LocalDate.of(2022, 12, 31))
                        .noteCP(19).noteEP(18).noteComport(19).build(),
                NoteAnnuelleEntity.builder()
                        .matricule(agents.get(2).getMatricule())
                        .dateDebut(LocalDate.of(2023, 1, 1))
                        .dateFin(LocalDate.of(2023, 12, 31))
                        .noteCP(19).noteEP(19).noteComport(20).build()
        );

        noteAnnuelleRepository.saveAll(notes);
        System.out.println("Seeded " + notes.size() + " NotesAnnuelles successfully.");
    }

    @Override
    public void clear() {
        safeClear(noteAnnuelleRepository);
    }
}
