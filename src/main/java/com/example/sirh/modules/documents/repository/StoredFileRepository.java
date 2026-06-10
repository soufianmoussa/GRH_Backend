package com.example.sirh.modules.documents.repository;

import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {

    Optional<StoredFile> findByAgentIdAndFileCategory(Long agentId, FileCategory fileCategory);

    boolean existsByAgentIdAndFileCategory(Long agentId, FileCategory fileCategory);

    List<StoredFile> findByDemandeCongeId(Long demandeCongeId);

    List<StoredFile> findByDemandeModificationId(Long demandeModificationId);

    void deleteAllByAgentId(Long agentId);

    void deleteAllByDemandeModificationId(Long demandeModificationId);

    Optional<StoredFile> findByDiplomeId(Long diplomeId);

    Optional<StoredFile> findByFormationId(Long formationId);

    void deleteAllByDiplomeId(Long diplomeId);

    void deleteAllByFormationId(Long formationId);

    Optional<StoredFile> findByAgentDocumentId(Long agentDocumentId);

    void deleteAllByAgentDocumentId(Long agentDocumentId);

    List<StoredFile> findByAdministrativeActId(Long administrativeActId);
}
