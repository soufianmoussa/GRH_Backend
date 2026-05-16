package com.example.sirh.service.demandeModification;

import com.example.sirh.dto.demandeModification.DemandeModificationDto;
import com.example.sirh.enums.TypeModification;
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
}
