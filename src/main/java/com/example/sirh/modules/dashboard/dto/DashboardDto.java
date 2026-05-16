package com.example.sirh.modules.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDto {
    private Long totalAgents;
    private Long postesOccupes;
    private Long congesEnCours;
    private Long accidentsMaladies;

    private List<ChartDataDto> congesChartData;
    private List<ChartDataDto> echellesChartData;

    private List<RecentActeDto> derniersActes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ChartDataDto {
        private String label;
        private Long value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentActeDto {
        private String matricule;
        private String typeDemande;
        private String dateAffectation;
    }
}
