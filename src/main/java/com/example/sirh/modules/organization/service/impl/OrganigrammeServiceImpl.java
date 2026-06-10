package com.example.sirh.modules.organization.service.impl;

import com.example.sirh.modules.organization.dto.OrganigrammeNodeDto;
import com.example.sirh.modules.organization.dto.OrganigrammePosteDto;
import com.example.sirh.modules.organization.dto.OrganigrammeResponsableDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.organization.entity.ResponsableUniteEntity;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.PosteRepository;
import com.example.sirh.modules.organization.repository.ResponsableUniteRepository;
import com.example.sirh.modules.organization.repository.UniteStructurelleRepository;
import com.example.sirh.modules.organization.service.OrganigrammeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrganigrammeServiceImpl implements OrganigrammeService {

    private final UniteStructurelleRepository uniteRepository;
    private final PosteRepository posteRepository;
    private final AffectationAgentPosteRepository affectationRepository;
    private final ResponsableUniteRepository responsableRepository;

    @Override
    @Transactional(readOnly = true)
    public List<OrganigrammeNodeDto> getOrganigramme() {
        List<UniteStructurelleEntity> unites = uniteRepository.findAll().stream()
                .filter(u -> u.getDateArchive() == null)
                .toList();
        List<PosteEntity> postes = posteRepository.findAll().stream()
                .filter(p -> p.getDateArchive() == null)
                .toList();
        List<AffectationAgentPosteEntity> activeAffectations =
                affectationRepository.findAll().stream()
                        .filter(a -> a.getStatut() == StatutAffectation.ACTIVE)
                        .toList();
        List<ResponsableUniteEntity> responsables = responsableRepository.findAll();

        Map<Long, Agent> activeAgentByPosteId = new HashMap<>();
        for (AffectationAgentPosteEntity aff : activeAffectations) {
            if (aff.getPoste() != null && aff.getPoste().getId() != null) {
                activeAgentByPosteId.put(aff.getPoste().getId(), aff.getAgent());
            }
        }

        Map<Long, List<OrganigrammePosteDto>> postesByUniteId = new HashMap<>();
        for (PosteEntity p : postes) {
            Long uniteId = p.getUniteStructurelle() != null ? p.getUniteStructurelle().getId() : null;
            if (uniteId == null) continue;

            Agent occupant = activeAgentByPosteId.get(p.getId());
            String fonctionLib = p.getFonction() != null ? p.getFonction().getLibelle() : null;

            OrganigrammePosteDto dto = OrganigrammePosteDto.builder()
                    .id(p.getId())
                    .codeCourt(p.getCodeCourt())
                    .libelle(p.getLibelleDuPoste())
                    .fonction(fonctionLib)
                    .occupant(occupant != null ? formatAgent(occupant) : null)
                    .statut(occupant != null ? "OCCUPE" : "VACANT")
                    .build();

            postesByUniteId.computeIfAbsent(uniteId, k -> new ArrayList<>()).add(dto);
        }

        Map<Long, OrganigrammeResponsableDto> responsableByUniteId = buildCurrentResponsables(responsables);

        Map<Long, OrganigrammeNodeDto> nodeById = new HashMap<>();
        for (UniteStructurelleEntity u : unites) {
            OrganigrammeNodeDto node = OrganigrammeNodeDto.builder()
                    .id(u.getId())
                    .code(u.getCode())
                    .abreviation(u.getAbreviation())
                    .libelle(u.getLibelle())
                    .type(u.getType())
                    .parentId(u.getParent() != null ? u.getParent().getId() : null)
                    .responsable(responsableByUniteId.get(u.getId()))
                    .postes(postesByUniteId.getOrDefault(u.getId(), new ArrayList<>()))
                    .children(new ArrayList<>())
                    .build();
            nodeById.put(u.getId(), node);
        }

        List<OrganigrammeNodeDto> roots = new ArrayList<>();
        for (OrganigrammeNodeDto node : nodeById.values()) {
            if (node.getParentId() == null) {
                roots.add(node);
            } else {
                OrganigrammeNodeDto parent = nodeById.get(node.getParentId());
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }

        Comparator<OrganigrammeNodeDto> byLibelle =
                Comparator.comparing(n -> n.getLibelle() == null ? "" : n.getLibelle(), String.CASE_INSENSITIVE_ORDER);
        sortRecursive(roots, byLibelle);

        return roots;
    }

    private Map<Long, OrganigrammeResponsableDto> buildCurrentResponsables(List<ResponsableUniteEntity> responsables) {
        LocalDate today = LocalDate.now();
        Map<Long, ResponsableUniteEntity> currentByUnite = new HashMap<>();
        Map<Long, ResponsableUniteEntity> latestByUnite = new HashMap<>();

        for (ResponsableUniteEntity r : responsables) {
            if (r.getUnite() == null || r.getUnite().getId() == null) continue;
            Long uniteId = r.getUnite().getId();

            boolean isCurrent =
                    (r.getDateDebut() == null || !r.getDateDebut().isAfter(today))
                            && (r.getDateFin() == null || !r.getDateFin().isBefore(today));

            if (isCurrent) {
                ResponsableUniteEntity existing = currentByUnite.get(uniteId);
                if (existing == null || newer(r, existing)) {
                    currentByUnite.put(uniteId, r);
                }
            } else {
                ResponsableUniteEntity existing = latestByUnite.get(uniteId);
                if (existing == null || newer(r, existing)) {
                    latestByUnite.put(uniteId, r);
                }
            }
        }

        Map<Long, OrganigrammeResponsableDto> result = new HashMap<>();

        for (Map.Entry<Long, ResponsableUniteEntity> e : currentByUnite.entrySet()) {
            result.put(e.getKey(), toResponsableDto(e.getValue(), "ACTIF"));
        }

        for (Map.Entry<Long, ResponsableUniteEntity> e : latestByUnite.entrySet()) {
            if (!result.containsKey(e.getKey())) {
                result.put(e.getKey(), toResponsableDto(e.getValue(), "EXPIRE"));
            }
        }

        return result;
    }

    private boolean newer(ResponsableUniteEntity a, ResponsableUniteEntity b) {
        LocalDate aDate = a.getDateDebut();
        LocalDate bDate = b.getDateDebut();
        if (aDate == null && bDate == null) return false;
        if (aDate == null) return false;
        if (bDate == null) return true;
        return aDate.isAfter(bDate);
    }

    private OrganigrammeResponsableDto toResponsableDto(ResponsableUniteEntity r, String statut) {
        Agent a = r.getAgent();
        if (a == null) return null;
        return OrganigrammeResponsableDto.builder()
                .agentId(a.getId())
                .nomComplet(formatAgent(a))
                .matricule(a.getMatricule())
                .statut(statut)
                .build();
    }

    private String formatAgent(Agent a) {
        String prenom = a.getPrenom() == null ? "" : a.getPrenom().trim();
        String nom = a.getNom() == null ? "" : a.getNom().trim();
        String full = (prenom + " " + nom).trim();
        return full.isEmpty() ? null : full;
    }

    private void sortRecursive(List<OrganigrammeNodeDto> nodes, Comparator<OrganigrammeNodeDto> cmp) {
        if (nodes == null || nodes.isEmpty()) return;
        nodes.sort(cmp);
        for (OrganigrammeNodeDto n : nodes) {
            sortRecursive(n.getChildren(), cmp);
            if (n.getPostes() != null) {
                n.getPostes().sort(Comparator.comparing(
                        p -> p.getLibelle() == null ? "" : p.getLibelle(),
                        String.CASE_INSENSITIVE_ORDER));
            }
        }
    }
}
