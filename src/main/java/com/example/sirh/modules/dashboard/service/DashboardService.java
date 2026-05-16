package com.example.sirh.modules.dashboard.service;

import com.example.sirh.modules.dashboard.dto.DashboardDto;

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
