package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.agent.dto.DemandeModificationDto;
import com.example.sirh.modules.agent.enums.TypeModification;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DemandeModificationService {

    DemandeModificationDto submit(TypeModification type, String payload, MultipartFile file);

    DemandeModificationDto approve(Long demandeId, String commentaire);

    DemandeModificationDto reject(Long demandeId, String commentaire);

    List<DemandeModificationDto> findByCurrentAgent();

    List<DemandeModificationDto> findPending();

    List<DemandeModificationDto> findAll();

    DemandeModificationDto findById(Long id);

    /**
     * Relance la vérification OCR du justificatif : confronte le document aux valeurs
     * demandées (nouveau RIB, identité de l'enfant). Verdict consultatif — l'approbation
     * et le rejet restent manuels.
     */
    DemandeModificationDto verifyDocument(Long demandeId);
}
