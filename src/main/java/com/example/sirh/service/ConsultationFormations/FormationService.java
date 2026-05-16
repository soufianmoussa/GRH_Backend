package com.example.sirh.service.ConsultationFormations;

import com.example.sirh.criteria.ConsultationFormations.FormationCriteria;
import com.example.sirh.dto.ConsultationFormations.FormationCreateUpdateRequest;
import com.example.sirh.dto.ConsultationFormations.FormationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FormationService {

    Page<FormationDto> findAll(FormationCriteria criteria, Pageable pageable);

    FormationDto findById(Long id);

    List<FormationDto> findByMatricule(String matricule);

    FormationDto create(FormationCreateUpdateRequest request);

    FormationDto update(Long id, FormationCreateUpdateRequest request);

    void delete(Long id);

    FormationDto uploadCertificate(Long formationId, MultipartFile file);

    void deleteCertificate(Long formationId);
}
