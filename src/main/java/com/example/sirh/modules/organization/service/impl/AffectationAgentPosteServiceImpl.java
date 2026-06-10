package com.example.sirh.modules.organization.service.impl;

import com.example.sirh.modules.organization.criteria.AffectationAgentPosteCriteria;
import com.example.sirh.modules.agent.dto.AgentDTO;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteCreateRequest;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteDto;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteUpdateRequest;
import com.example.sirh.modules.organization.dto.CloseAffectationRequest;
import com.example.sirh.modules.organization.dto.PosteDto;
import com.example.sirh.modules.organization.dto.TransferAffectationRequest;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.mapper.AgentMapper;
import com.example.sirh.modules.organization.mapper.AffectationAgentPosteMapper;
import com.example.sirh.modules.organization.mapper.PosteMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.PosteRepository;
import com.example.sirh.modules.organization.service.AffectationAgentPosteService;
import com.example.sirh.modules.organization.service.HistoriqueAffectationGenerator;
import com.example.sirh.modules.organization.specification.AffectationAgentPosteSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AffectationAgentPosteServiceImpl implements AffectationAgentPosteService {

    private final AffectationAgentPosteRepository repository;
    private final AgentRepository agentRepository;
    private final PosteRepository posteRepository;
    private final AffectationAgentPosteMapper mapper;
    private final AgentMapper agentMapper;
    private final PosteMapper posteMapper;
    private final HistoriqueAffectationGenerator historiqueGenerator;

    @Override
    @Transactional
    public AffectationAgentPosteDto create(AffectationAgentPosteCreateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agent introuvable, id=" + request.getAgentId()));

        PosteEntity poste = posteRepository.findById(request.getPosteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Poste introuvable, id=" + request.getPosteId()));

        validateDates(request.getDateDebut(), request.getDateFin());
        validateNoOverlapForAgent(request.getAgentId(), request.getDateDebut(), request.getDateFin(), 0L);
        validateNoOverlapForPoste(request.getPosteId(), request.getDateDebut(), request.getDateFin(), 0L);

        AffectationAgentPosteEntity entity = AffectationAgentPosteEntity.builder()
                .agent(agent)
                .poste(poste)
                .dateDebut(request.getDateDebut())
                .dateFin(request.getDateFin())
                .statut(StatutAffectation.ACTIVE)
                .motif(request.getMotif())
                .build();

        AffectationAgentPosteEntity saved = repository.save(entity);
        historiqueGenerator.recordCreation(saved);
        return enrichDto(mapper.toDto(saved), saved);
    }

    @Override
    @Transactional
    public AffectationAgentPosteDto update(Long id, AffectationAgentPosteUpdateRequest request) {
        AffectationAgentPosteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Affectation introuvable, id=" + id));

        if (entity.getStatut() == StatutAffectation.CLOTUREE) {
            throw new BadRequestException(
                    "Impossible de modifier une affectation clôturée (id=" + id + ").");
        }

        if (request.getDateDebut() != null) {
            entity.setDateDebut(request.getDateDebut());
        }
        if (request.getDateFin() != null) {
            entity.setDateFin(request.getDateFin());
        }
        if (request.getMotif() != null) {
            entity.setMotif(request.getMotif());
        }

        validateDates(entity.getDateDebut(), entity.getDateFin());
        validateNoOverlapForAgent(entity.getAgent().getId(), entity.getDateDebut(), entity.getDateFin(), id);
        validateNoOverlapForPoste(entity.getPoste().getId(), entity.getDateDebut(), entity.getDateFin(), id);

        AffectationAgentPosteEntity saved = repository.save(entity);
        return enrichDto(mapper.toDto(saved), saved);
    }

    @Override
    @Transactional
    public AffectationAgentPosteDto close(Long id, CloseAffectationRequest request) {
        AffectationAgentPosteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Affectation introuvable, id=" + id));

        if (entity.getStatut() == StatutAffectation.CLOTUREE) {
            throw new BadRequestException(
                    "Cette affectation est déjà clôturée (id=" + id + ").");
        }

        if (request.getDateFin().isBefore(entity.getDateDebut())) {
            throw new BadRequestException(
                    "La date de fin (" + request.getDateFin()
                            + ") ne peut pas être antérieure à la date de début ("
                            + entity.getDateDebut() + ").");
        }

        entity.setDateFin(request.getDateFin());
        entity.setStatut(StatutAffectation.CLOTUREE);

        if (request.getMotif() != null) {
            entity.setMotif(request.getMotif());
        }

        AffectationAgentPosteEntity saved = repository.save(entity);
        historiqueGenerator.recordClosure(saved);
        return enrichDto(mapper.toDto(saved), saved);
    }

    @Override
    @Transactional
    public AffectationAgentPosteDto transfer(TransferAffectationRequest request) {
        if (request.getFromPosteId().equals(request.getToPosteId())) {
            throw new BadRequestException("Le poste de destination doit être différent du poste d'origine.");
        }

        AffectationAgentPosteEntity current = repository
                .findByAgentIdAndPosteIdAndStatut(request.getAgentId(), request.getFromPosteId(), StatutAffectation.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune affectation active de cet agent sur le poste d'origine."));

        PosteEntity toPoste = posteRepository.findById(request.getToPosteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Poste introuvable, id=" + request.getToPosteId()));

        LocalDate transferDate = request.getDateTransfert();
        if (!transferDate.isAfter(current.getDateDebut())) {
            throw new BadRequestException(
                    "La date de transfert (" + transferDate + ") doit être postérieure au début de l'affectation actuelle ("
                            + current.getDateDebut() + ").");
        }

        // 1) Clôture de l'affectation courante la veille du transfert.
        current.setDateFin(transferDate.minusDays(1));
        current.setStatut(StatutAffectation.CLOTUREE);
        if (request.getMotif() != null) {
            current.setMotif(request.getMotif());
        }
        AffectationAgentPosteEntity closed = repository.save(current);

        // 2) Nouvelle affectation (ouverte) sur le poste de destination.
        validateNoOverlapForAgent(request.getAgentId(), transferDate, null, 0L);
        validateNoOverlapForPoste(request.getToPosteId(), transferDate, null, 0L);

        AffectationAgentPosteEntity created = AffectationAgentPosteEntity.builder()
                .agent(closed.getAgent())
                .poste(toPoste)
                .dateDebut(transferDate)
                .statut(StatutAffectation.ACTIVE)
                .motif(request.getMotif())
                .build();
        AffectationAgentPosteEntity savedNew = repository.save(created);

        // 3) Single TRANSFERT audit row capturing the before/after state.
        historiqueGenerator.recordTransfer(closed, savedNew, request.getMotif());

        return enrichDto(mapper.toDto(savedNew), savedNew);
    }

    @Override
    @Transactional
    public AffectationAgentPosteDto findById(Long id) {
        autoClotureExpired();
        AffectationAgentPosteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Affectation introuvable, id=" + id));
        return enrichDto(mapper.toDto(entity), entity);
    }

    @Override
    @Transactional
    public Page<AffectationAgentPosteDto> findAll(AffectationAgentPosteCriteria criteria, Pageable pageable) {
        autoClotureExpired();
        var spec = AffectationAgentPosteSpecification.build(criteria);
        return repository.findAll(spec, pageable)
                .map(entity -> enrichDto(mapper.toDto(entity), entity));
    }

    @Override
    @Transactional
    public List<AffectationAgentPosteDto> findByAgent(Long agentId) {
        autoClotureExpired();
        if (!agentRepository.existsById(agentId)) {
            throw new ResourceNotFoundException("Agent introuvable, id=" + agentId);
        }
        return repository.findByAgentIdOrderByDateDebutDesc(agentId)
                .stream()
                .map(entity -> enrichDto(mapper.toDto(entity), entity))
                .toList();
    }

    @Override
    @Transactional
    public List<AffectationAgentPosteDto> findByPoste(Long posteId) {
        autoClotureExpired();
        if (!posteRepository.existsById(posteId)) {
            throw new ResourceNotFoundException("Poste introuvable, id=" + posteId);
        }
        return repository.findByPosteIdOrderByDateDebutDesc(posteId)
                .stream()
                .map(entity -> enrichDto(mapper.toDto(entity), entity))
                .toList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Affectation introuvable, id=" + id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getStats() {
        long active = repository.countByStatut(StatutAffectation.ACTIVE);
        long cloturee = repository.countByStatut(StatutAffectation.CLOTUREE);
        return Map.of(
                "total", active + cloturee,
                "active", active,
                "cloturee", cloturee
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgentDTO> findAvailableAgents() {
        return agentMapper.toDtoList(agentRepository.findAgentsWithoutActiveAffectation());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PosteDto> findAvailablePostes() {
        return posteRepository.findPostesWithoutActiveAffectation()
                .stream()
                .map(posteMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void clotureExpiredAffectations() {
        autoClotureExpired();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportExcel(AffectationAgentPosteCriteria criteria) {
        List<AffectationAgentPosteEntity> rows = repository.findAll(
                AffectationAgentPosteSpecification.build(criteria), Sort.by("dateDebut").descending());

        String[] headers = {
                "Matricule", "Nom", "Prénom", "Poste", "Code court", "Unité",
                "Date début", "Date fin", "Statut", "Motif"
        };
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Historique affectations");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int r = 1;
            for (AffectationAgentPosteEntity a : rows) {
                Agent agent = a.getAgent();
                PosteEntity poste = a.getPoste();
                String unite = (poste != null && poste.getUniteStructurelle() != null)
                        ? poste.getUniteStructurelle().getLibelle() : "";

                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(agent != null ? nullSafe(agent.getMatricule()) : "");
                row.createCell(1).setCellValue(agent != null ? nullSafe(agent.getNom()) : "");
                row.createCell(2).setCellValue(agent != null ? nullSafe(agent.getPrenom()) : "");
                row.createCell(3).setCellValue(poste != null ? nullSafe(poste.getLibelleDuPoste()) : "");
                row.createCell(4).setCellValue(poste != null ? nullSafe(poste.getCodeCourt()) : "");
                row.createCell(5).setCellValue(nullSafe(unite));
                row.createCell(6).setCellValue(a.getDateDebut() != null ? a.getDateDebut().format(df) : "");
                row.createCell(7).setCellValue(a.getDateFin() != null ? a.getDateFin().format(df) : "");
                row.createCell(8).setCellValue(a.getStatut() != null ? a.getStatut().name() : "");
                row.createCell(9).setCellValue(nullSafe(a.getMotif()));
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Échec de la génération du fichier Excel des affectations", ex);
        }
    }

    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }

    // -------------------------------------------------------------------------
    // Auto-cloture helper
    // -------------------------------------------------------------------------

    private void autoClotureExpired() {
        List<AffectationAgentPosteEntity> expired = repository
                .findAllByStatutAndDateFinBefore(StatutAffectation.ACTIVE, LocalDate.now());
        for (AffectationAgentPosteEntity entity : expired) {
            entity.setStatut(StatutAffectation.CLOTUREE);
            AffectationAgentPosteEntity saved = repository.save(entity);
            historiqueGenerator.recordClosure(saved);
            log.info("Auto-clôture de l'affectation id={} (dateFin={})", saved.getId(), saved.getDateFin());
        }
    }

    // -------------------------------------------------------------------------
    // Validation helpers
    // -------------------------------------------------------------------------

    private void validateDates(LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin != null && dateFin.isBefore(dateDebut)) {
            throw new BadRequestException(
                    "La date de fin (" + dateFin
                            + ") ne peut pas être antérieure à la date de début ("
                            + dateDebut + ").");
        }
    }

    /**
     * Ensures no other affectation for the same agent overlaps with [dateDebut, dateFin].
     * excludeId = 0 for create, = the current entity id for update.
     */
    private void validateNoOverlapForAgent(Long agentId, LocalDate dateDebut, LocalDate dateFin, Long excludeId) {
        List<AffectationAgentPosteEntity> overlaps;
        if (dateFin != null) {
            overlaps = repository.findOverlappingByAgent(agentId, dateDebut, dateFin, excludeId);
        } else {
            overlaps = repository.findOverlappingByAgentOpenEnded(agentId, dateDebut, excludeId);
        }

        if (!overlaps.isEmpty()) {
            AffectationAgentPosteEntity conflict = overlaps.getFirst();
            String conflictRange = conflict.getDateDebut()
                    + " → " + (conflict.getDateFin() != null ? conflict.getDateFin() : "en cours");
            throw new ConflictException(
                    "L'agent a déjà une affectation sur la période " + conflictRange
                            + " (poste '" + conflict.getPoste().getLibelleDuPoste()
                            + "'). Les périodes d'affectation ne peuvent pas se chevaucher.");
        }
    }

    /**
     * Ensures no other affectation for the same poste overlaps with [dateDebut, dateFin].
     */
    private void validateNoOverlapForPoste(Long posteId, LocalDate dateDebut, LocalDate dateFin, Long excludeId) {
        List<AffectationAgentPosteEntity> overlaps;
        if (dateFin != null) {
            overlaps = repository.findOverlappingByPoste(posteId, dateDebut, dateFin, excludeId);
        } else {
            overlaps = repository.findOverlappingByPosteOpenEnded(posteId, dateDebut, excludeId);
        }

        if (!overlaps.isEmpty()) {
            AffectationAgentPosteEntity conflict = overlaps.getFirst();
            String conflictRange = conflict.getDateDebut()
                    + " → " + (conflict.getDateFin() != null ? conflict.getDateFin() : "en cours");
            throw new ConflictException(
                    "Le poste est déjà occupé sur la période " + conflictRange
                            + " (agent matricule=" + conflict.getAgent().getMatricule()
                            + "). Les périodes d'occupation ne peuvent pas se chevaucher.");
        }
    }

    private AffectationAgentPosteDto enrichDto(AffectationAgentPosteDto dto, AffectationAgentPosteEntity entity) {
        if (entity.getPoste() != null && entity.getPoste().getUniteStructurelle() != null) {
            dto.setUniteLibelle(entity.getPoste().getUniteStructurelle().getLibelle());
        }
        return dto;
    }
}
