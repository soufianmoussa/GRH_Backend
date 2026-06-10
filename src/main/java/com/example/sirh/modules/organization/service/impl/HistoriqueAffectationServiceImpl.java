package com.example.sirh.modules.organization.service.impl;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.organization.criteria.HistoriqueAffectationCriteria;
import com.example.sirh.modules.organization.dto.AuditCenterStatsDto;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationDto;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationTimelineDto;
import com.example.sirh.modules.organization.entity.HistoriqueAffectationEntity;
import com.example.sirh.modules.organization.enums.MouvementType;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.organization.mapper.HistoriqueAffectationMapper;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.HistoriqueAffectationRepository;
import com.example.sirh.modules.organization.service.HistoriqueAffectationService;
import com.example.sirh.modules.organization.specification.HistoriqueAffectationSpecification;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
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
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoriqueAffectationServiceImpl implements HistoriqueAffectationService {

    private final HistoriqueAffectationRepository repository;
    private final HistoriqueAffectationMapper mapper;
    private final AgentRepository agentRepository;
    private final AffectationAgentPosteRepository affectationRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<HistoriqueAffectationDto> findAll(HistoriqueAffectationCriteria criteria, Pageable pageable) {
        return repository.findAll(HistoriqueAffectationSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public HistoriqueAffectationDto findById(Long id) {
        HistoriqueAffectationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HistoriqueAffectation not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    @Transactional
    public HistoriqueAffectationDto create(HistoriqueAffectationCreateUpdateRequest request) {
        if (request.getMatricule() == null || request.getMatricule().trim().isEmpty()) {
            throw new BadRequestException("Matricule est obligatoire");
        }
        if (request.getDateEffet() == null) {
            throw new BadRequestException("Date d'effet est obligatoire");
        }

        if (repository.existsByMatriculeIgnoreCaseAndDateEffet(request.getMatricule(), request.getDateEffet())) {
            throw new BadRequestException("Historique déjà existant pour ce matricule et cette date d'effet");
        }

        HistoriqueAffectationEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public HistoriqueAffectationDto update(Long id, HistoriqueAffectationCreateUpdateRequest request) {
        HistoriqueAffectationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HistoriqueAffectation not found id=" + id));

        String newMatricule = request.getMatricule() != null ? request.getMatricule() : entity.getMatricule();
        var newDateEffet = request.getDateEffet() != null ? request.getDateEffet() : entity.getDateEffet();

        boolean changedKey =
                !newMatricule.equalsIgnoreCase(entity.getMatricule())
                        || !newDateEffet.equals(entity.getDateEffet());

        if (changedKey && repository.existsByMatriculeIgnoreCaseAndDateEffetAndIdNot(newMatricule, newDateEffet, id)) {
            throw new BadRequestException("Historique déjà existant pour ce matricule et cette date d'effet");
        }

        mapper.updateEntityFromRequest(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("HistoriqueAffectation not found id=" + id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditCenterStatsDto getStats(HistoriqueAffectationCriteria criteria) {
        Specification<HistoriqueAffectationEntity> spec = HistoriqueAffectationSpecification.build(criteria);

        long total = repository.count(spec);

        Specification<HistoriqueAffectationEntity> transferts = spec.and(
                (root, q, cb) -> cb.equal(root.get("type"), MouvementType.TRANSFERT));
        long transfertCount = repository.count(transferts);

        Specification<HistoriqueAffectationEntity> actives = spec.and(
                (root, q, cb) -> cb.equal(root.get("statut"), StatutAffectation.ACTIVE));
        long activeCount = repository.count(actives);

        Specification<HistoriqueAffectationEntity> cloturees = spec.and(
                (root, q, cb) -> cb.equal(root.get("statut"), StatutAffectation.CLOTUREE));
        long clotureeCount = repository.count(cloturees);

        long postesLiberes = affectationRepository.countPostesWithoutActiveAffectation();

        return AuditCenterStatsDto.builder()
                .totalMouvements(total)
                .affectationsActives(activeCount)
                .transferts(transfertCount)
                .postesLiberes(postesLiberes)
                .affectationsCloturees(clotureeCount)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueAffectationTimelineDto> getAgentTimeline(Long agentId) {
        if (!agentRepository.existsById(agentId)) {
            throw new ResourceNotFoundException("Agent introuvable, id=" + agentId);
        }
        return repository.findByAgentIdOrderByDateEffetDescIdDesc(agentId)
                .stream()
                .map(mapper::toTimelineDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportExcel(HistoriqueAffectationCriteria criteria) {
        Specification<HistoriqueAffectationEntity> spec = HistoriqueAffectationSpecification.build(criteria);
        List<HistoriqueAffectationEntity> rows = repository.findAll(
                spec, Sort.by("dateEffet").descending().and(Sort.by("id").descending()));

        String[] headers = {
                "Date mouvement", "Agent", "Matricule", "Type",
                "Ancien poste", "Nouveau poste", "Ancienne unité", "Nouvelle unité",
                "Statut", "Motif", "Effectué par", "Date système"
        };
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Audit affectations");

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
            for (HistoriqueAffectationEntity h : rows) {
                Agent agent = h.getAgent();
                String agentFullName = buildAgentFullName(h, agent);

                String ancienPoste = h.getAncienPoste() != null
                        ? nullSafe(h.getAncienPoste().getLibelleDuPoste())
                        : nullSafe(h.getAncienneImpBudg());
                String nouveauPoste = h.getNouveauPoste() != null
                        ? nullSafe(h.getNouveauPoste().getLibelleDuPoste())
                        : nullSafe(h.getNouvelleImpBudg());
                String ancienneUnite = h.getAncienneUnite() != null
                        ? nullSafe(h.getAncienneUnite().getLibelle())
                        : "";
                String nouvelleUnite = h.getNouvelleUnite() != null
                        ? nullSafe(h.getNouvelleUnite().getLibelle())
                        : "";

                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(h.getDateEffet() != null ? h.getDateEffet().format(df) : "");
                row.createCell(1).setCellValue(agentFullName);
                row.createCell(2).setCellValue(nullSafe(h.getMatricule()));
                row.createCell(3).setCellValue(h.getType() != null ? h.getType().name() : "");
                row.createCell(4).setCellValue(ancienPoste);
                row.createCell(5).setCellValue(nouveauPoste);
                row.createCell(6).setCellValue(ancienneUnite);
                row.createCell(7).setCellValue(nouvelleUnite);
                row.createCell(8).setCellValue(h.getStatut() != null ? h.getStatut().name() : "");
                row.createCell(9).setCellValue(nullSafe(h.getMotif()));
                row.createCell(10).setCellValue(nullSafe(h.getPerformedBy()));
                row.createCell(11).setCellValue(h.getCreatedAt() != null ? h.getCreatedAt().format(dtf) : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Échec de la génération du fichier Excel d'audit", ex);
        }
    }

    private static String buildAgentFullName(HistoriqueAffectationEntity h, Agent agent) {
        String nom = h.getAgentNomSnapshot();
        String prenom = h.getAgentPrenomSnapshot();
        if (nom == null && agent != null) nom = agent.getNom();
        if (prenom == null && agent != null) prenom = agent.getPrenom();
        String full = (nullSafe(prenom) + " " + nullSafe(nom)).trim();
        return full.isEmpty() ? nullSafe(h.getMatricule()) : full;
    }

    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
