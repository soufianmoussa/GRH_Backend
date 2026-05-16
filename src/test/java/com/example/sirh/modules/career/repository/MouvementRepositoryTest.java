package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.entity.Mouvement;
import com.example.sirh.modules.career.enums.TypeActe;
import com.example.sirh.modules.agent.repository.AgentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class MouvementRepositoryTest {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private MouvementRepository mouvementRepository;

    @Autowired
    private AgentRepository agentRepository;

    private Agent saveAgent(String matricule) {
        Agent agent = new Agent();
        agent.setMatricule(matricule);
        return agentRepository.save(agent);
    }

    @Test
    public void shouldSaveAndRetrieveMouvement() {
        // Arrange
        Mouvement mouvement = Mouvement.builder()
                .agent(saveAgent("99991111"))
                .dateEffet(LocalDate.of(2023, 1, 1))
                .dateFinPrevisionnelle(LocalDate.of(2023, 12, 31))
                .acte("Transfert")
                .typeActe(TypeActe.SA)
                .annule(false)
                .build();

        // Act
        Mouvement savedMouvement = mouvementRepository.save(mouvement);
        Optional<Mouvement> retrievedMouvement = mouvementRepository.findById(savedMouvement.getId());

        // Assert
        assertTrue(retrievedMouvement.isPresent());
        assertEquals("99991111", retrievedMouvement.get().getAgent().getMatricule());
        assertEquals(TypeActe.SA, retrievedMouvement.get().getTypeActe());
        assertNotNull(savedMouvement.getId()); // ID généré par BD
    }

    @Test
    public void shouldDeleteMouvement() {
        // Arrange
        Mouvement mouvement = Mouvement.builder()
                .agent(saveAgent("DeleteMe"))
                .dateEffet(LocalDate.of(2023, 1, 1))
                .dateFinPrevisionnelle(LocalDate.of(2023, 12, 31))
                .acte("Suppression")
                .typeActe(TypeActe.SA) // <-- LIGNE MANQUANTE AJOUTÉE ICI
                .annule(false)
                .build();

        Mouvement savedMouvement = mouvementRepository.save(mouvement);
        Long id = savedMouvement.getId();

        // Act
        mouvementRepository.deleteById(id);
        Optional<Mouvement> deletedMouvement = mouvementRepository.findById(id);

        // Assert
        assertFalse(deletedMouvement.isPresent());
    }

    @Test
    public void shouldCreateMouvement() {
        // Arrange
        Mouvement mouvement = Mouvement.builder()
                .agent(saveAgent("CreateMe"))
                .dateEffet(LocalDate.of(2023, 3, 1))
                .dateFinPrevisionnelle(LocalDate.of(2023, 8, 30))
                .acte("Nouvel Acte")
                .typeActe(TypeActe.SA)
                .annule(false)
                .build();

        // Act
        Mouvement savedMouvement = mouvementRepository.save(mouvement);

        // Assert
        assertNotNull(savedMouvement);
        assertNotNull(savedMouvement.getId());
        assertEquals("CreateMe", savedMouvement.getAgent().getMatricule());
    }

    @Test
    public void shouldUpdateMouvement() {
        // Arrange
        Mouvement mouvement = Mouvement.builder()
                .agent(saveAgent("UpdateMe"))
                .dateEffet(LocalDate.of(2023, 1, 1))
                .dateFinPrevisionnelle(LocalDate.of(2023, 12, 31))
                .acte("Creation")
                .typeActe(TypeActe.SA)
                .annule(false)
                .build();
        Mouvement savedMouvement = mouvementRepository.save(mouvement);

        // Act
        savedMouvement.setActe("Modification");
        Agent updatedAgent = saveAgent("UpdatedMat");
        savedMouvement.setAgent(updatedAgent);
        Mouvement updatedMouvement = mouvementRepository.save(savedMouvement);
        Optional<Mouvement> retrievedMouvement = mouvementRepository.findById(updatedMouvement.getId());

        // Assert
        assertTrue(retrievedMouvement.isPresent());
        assertEquals("Modification", retrievedMouvement.get().getActe());
        assertEquals("UpdatedMat", retrievedMouvement.get().getAgent().getMatricule());
    }
}
