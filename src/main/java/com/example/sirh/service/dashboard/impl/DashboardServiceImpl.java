package com.example.sirh.service.dashboard.impl;

import com.example.sirh.dto.dashboard.DashboardDto;
import com.example.sirh.entity.mouvement.Mouvement;
import com.example.sirh.enums.StatutAffectation;
import com.example.sirh.enums.TypeActe;
import com.example.sirh.repository.Diplome.DiplomeRepository;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.gestionOrganisationelle.AffectationAgentPosteRepository;
import com.example.sirh.repository.demandesConges.DemandeCongeRepository;
import com.example.sirh.repository.echelle.EchelleRepository;
import com.example.sirh.repository.gestionDesAbsences.CongeAbsenceRepository;
import com.example.sirh.repository.gestionDesMaternite.AccidentMaladieRepository;
import com.example.sirh.repository.mouvement.MouvementRepository;
import com.example.sirh.service.dashboard.DashboardService;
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
                    d.getSpecialite() != null ? d.getSpecialite().getLibelle() : "Non spécifiée", 
                    Collectors.counting()));

        return diplomesBySpecialite.entrySet().stream()
                .map(e -> new DashboardDto.ChartDataDto(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }




}
