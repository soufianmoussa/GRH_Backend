package com.example.sirh.service.dashboard;

import com.example.sirh.dto.dashboard.DashboardDto;

import java.util.List;

public interface DashboardService {
    DashboardDto getDashboardStats();
    
    // KPI Methods
    Long getTotalAgents();
    Long getTotalPostes();
    Long getCongesEnCours();
    Long getAccidentsMaladies();

    // Visualization Methods
    List<DashboardDto.ChartDataDto> getCongesChartData();
    List<DashboardDto.ChartDataDto> getEchellesChartData();

}
