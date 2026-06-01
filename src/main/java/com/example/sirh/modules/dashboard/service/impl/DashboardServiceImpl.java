package com.example.sirh.modules.dashboard.service.impl;

import com.example.sirh.modules.dashboard.dto.DashboardDto;
import com.example.sirh.modules.career.entity.Mouvement;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.career.enums.TypeActe;
import com.example.sirh.modules.diplomas.repository.DiplomeRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.career.repository.EchelleRepository;
import com.example.sirh.modules.leave.repository.CongeAbsenceRepository;
import com.example.sirh.modules.leave.repository.AccidentMaladieRepository;
import com.example.sirh.modules.career.repository.MouvementRepository;
import com.example.sirh.modules.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final AgentRepository agentRepository;
    private final AffectationAgentPosteRepository affectationAgentPosteRepository;
    private final DemandeCongeRepository demandeCongeRepository;
    private final CongeAbsenceRepository congeAbsenceRepository;
    private final AccidentMaladieRepository accidentMaladieRepository;
    private final EchelleRepository echelleRepository;
    private final MouvementRepository mouvementRepository;
    private final DiplomeRepository diplomeRepository;

    @Override
    public DashboardDto getDashboardStats() {
        return DashboardDto.builder()
                .totalAgents(getTotalAgents())
                .postesOccupes(getTotalPostes())
                .congesEnCours(getCongesEnCours())
                .accidentsMaladies(getAccidentsMaladies())
                .congesChartData(getCongesChartData())
                .echellesChartData(getEchellesChartData())

                .build();
    }

    @Override
    public Long getTotalAgents() {
        return agentRepository.count();
    }

    @Override
    public Long getTotalPostes() {
        return affectationAgentPosteRepository.countByStatut(StatutAffectation.ACTIVE);
    }

    @Override
    public Long getCongesEnCours() {
        LocalDate today = LocalDate.now();
        return congeAbsenceRepository.countByDateDebutLessThanEqualAndDateFinGreaterThanEqual(today, today);
    }

    @Override
    public Long getAccidentsMaladies() {
        return accidentMaladieRepository.count();
    }

    @Override
    public List<DashboardDto.ChartDataDto> getCongesChartData() {
        LocalDate today = LocalDate.now();
        Map<String, Long> congesByType = congeAbsenceRepository.findByDateDebutLessThanEqualAndDateFinGreaterThanEqual(today, today).stream()
                .filter(c -> c.getCategorieAbsence() != null)
                .collect(Collectors.groupingBy(c -> c.getCategorieAbsence(), Collectors.counting()));
        
        return congesByType.entrySet().stream()
                .map(e -> new DashboardDto.ChartDataDto(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    @Override
    public List<DashboardDto.ChartDataDto> getEchellesChartData() {
        Map<String, Long> diplomesBySpecialite = diplomeRepository.findAll().stream()
                .collect(Collectors.groupingBy(d ->
                    d.getSpecialite() != null && !d.getSpecialite().isBlank() ? d.getSpecialite() : "Non spécifiée",
                    Collectors.counting()));

        return diplomesBySpecialite.entrySet().stream()
                .map(e -> new DashboardDto.ChartDataDto(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }




}
