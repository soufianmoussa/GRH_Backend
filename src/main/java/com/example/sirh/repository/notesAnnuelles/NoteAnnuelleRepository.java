package com.example.sirh.repository.notesAnnuelles;

import com.example.sirh.entity.notesAnnuelles.NoteAnnuelleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface NoteAnnuelleRepository extends JpaRepository<NoteAnnuelleEntity, Long>,
        JpaSpecificationExecutor<NoteAnnuelleEntity> {

    Page<NoteAnnuelleEntity> findByMatricule(String matricule, Pageable pageable);

    Page<NoteAnnuelleEntity> findByMatriculeIn(Collection<String> matricules, Pageable pageable);
}
